package com.campus.erp.auth;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Base64;
import java.util.HexFormat;
import java.util.List;
import javax.crypto.Cipher;
import javax.crypto.Mac;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class MfaService {
    private static final SecureRandom RANDOM = new SecureRandom();
    private static final String BASE32 = "ABCDEFGHIJKLMNOPQRSTUVWXYZ234567";
    private static final int PERIOD_SECONDS = 30;
    private final UserRepository userRepository;
    private final MfaRecoveryCodeRepository recoveryCodeRepository;
    private final byte[] encryptionKey;

    public MfaService(UserRepository userRepository, MfaRecoveryCodeRepository recoveryCodeRepository,
                      @Value("${app.security.mfa.encryption-key:${jwt.secret}}") String encryptionSecret) {
        this.userRepository = userRepository;
        this.recoveryCodeRepository = recoveryCodeRepository;
        try {
            encryptionKey = MessageDigest.getInstance("SHA-256")
                    .digest((encryptionSecret + ":campusos-mfa-secret").getBytes(StandardCharsets.UTF_8));
        } catch (GeneralSecurityException ex) {
            throw new IllegalStateException("AES key derivation is unavailable", ex);
        }
    }

    @Transactional
    public MfaSetup setup(User user) {
        User managed = userRepository.findById(user.getId()).orElseThrow();
        if (managed.isMfaEnabled()) throw new IllegalStateException("MFA is already enabled");
        byte[] secret = new byte[20];
        RANDOM.nextBytes(secret);
        String encodedSecret = encodeBase32(secret);
        managed.setMfaSecret(encrypt(encodedSecret));
        userRepository.save(managed);
        String label = URLEncoder.encode("CampusOS:" + managed.getUsername(), StandardCharsets.UTF_8);
        String issuer = URLEncoder.encode("CampusOS", StandardCharsets.UTF_8);
        return new MfaSetup(encodedSecret, "otpauth://totp/" + label + "?secret=" + encodedSecret
                + "&issuer=" + issuer + "&algorithm=SHA1&digits=6&period=30");
    }

    @Transactional
    public List<String> confirmSetup(User user, String code) {
        User managed = userRepository.findById(user.getId()).orElseThrow();
        if (managed.getMfaSecret() == null || !verifyTotp(decrypt(managed.getMfaSecret()), code, Instant.now())) {
            throw new BadCredentialsException("Invalid authenticator code");
        }
        managed.setMfaEnabled(true);
        userRepository.save(managed);
        recoveryCodeRepository.deleteByUserId(managed.getId());
        List<String> codes = new ArrayList<>();
        for (int i = 0; i < 10; i++) {
            byte[] random = new byte[8];
            RANDOM.nextBytes(random);
            String recovery = HexFormat.of().withUpperCase().formatHex(random);
            codes.add(recovery);
            recoveryCodeRepository.save(new MfaRecoveryCode(managed.getId(), hash(recovery)));
        }
        return List.copyOf(codes);
    }

    @Transactional
    public boolean verify(User user, String suppliedCode) {
        User managed = userRepository.findById(user.getId()).orElse(null);
        if (managed == null || !managed.isMfaEnabled() || suppliedCode == null || suppliedCode.isBlank()) return false;
        if (verifyTotp(decrypt(managed.getMfaSecret()), suppliedCode, Instant.now())) return true;
        MfaRecoveryCode recovery = recoveryCodeRepository
                .findByUserIdAndCodeHashAndUsedAtIsNull(managed.getId(), hash(normalizeRecoveryCode(suppliedCode)))
                .orElse(null);
        if (recovery == null) return false;
        recovery.setUsedAt(Instant.now());
        recoveryCodeRepository.save(recovery);
        return true;
    }

    private String encrypt(String value) {
        try {
            byte[] nonce = new byte[12];
            RANDOM.nextBytes(nonce);
            Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
            cipher.init(Cipher.ENCRYPT_MODE, new SecretKeySpec(encryptionKey, "AES"), new GCMParameterSpec(128, nonce));
            byte[] ciphertext = cipher.doFinal(value.getBytes(StandardCharsets.UTF_8));
            byte[] combined = new byte[nonce.length + ciphertext.length];
            System.arraycopy(nonce, 0, combined, 0, nonce.length);
            System.arraycopy(ciphertext, 0, combined, nonce.length, ciphertext.length);
            return Base64.getEncoder().encodeToString(combined);
        } catch (GeneralSecurityException ex) {
            throw new IllegalStateException("Could not protect MFA secret", ex);
        }
    }

    private String decrypt(String value) {
        try {
            byte[] combined = Base64.getDecoder().decode(value);
            byte[] nonce = java.util.Arrays.copyOfRange(combined, 0, 12);
            byte[] ciphertext = java.util.Arrays.copyOfRange(combined, 12, combined.length);
            Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
            cipher.init(Cipher.DECRYPT_MODE, new SecretKeySpec(encryptionKey, "AES"), new GCMParameterSpec(128, nonce));
            return new String(cipher.doFinal(ciphertext), StandardCharsets.UTF_8);
        } catch (GeneralSecurityException | IllegalArgumentException ex) {
            throw new IllegalStateException("Could not read MFA secret; verify JWT_SECRET matches the key used at setup", ex);
        }
    }

    private static boolean verifyTotp(String secret, String code, Instant now) {
        if (code == null || !code.matches("\\d{6}")) return false;
        byte[] key = decodeBase32(secret);
        long counter = now.getEpochSecond() / PERIOD_SECONDS;
        for (long offset = -1; offset <= 1; offset++) {
            String expected = totp(key, counter + offset);
            if (MessageDigest.isEqual(expected.getBytes(StandardCharsets.US_ASCII), code.getBytes(StandardCharsets.US_ASCII))) return true;
        }
        return false;
    }

    public static String totpCode(String secret, Instant now) {
        return totp(decodeBase32(secret), now.getEpochSecond() / PERIOD_SECONDS);
    }

    private static String totp(byte[] key, long counter) {
        try {
            byte[] message = new byte[8];
            for (int i = 7; i >= 0; i--) { message[i] = (byte) counter; counter >>>= 8; }
            Mac mac = Mac.getInstance("HmacSHA1");
            mac.init(new SecretKeySpec(key, "HmacSHA1"));
            byte[] hash = mac.doFinal(message);
            int offset = hash[hash.length - 1] & 0x0f;
            int binary = ((hash[offset] & 0x7f) << 24) | ((hash[offset + 1] & 0xff) << 16)
                    | ((hash[offset + 2] & 0xff) << 8) | (hash[offset + 3] & 0xff);
            return String.format("%06d", binary % 1_000_000);
        } catch (GeneralSecurityException ex) { throw new IllegalStateException("TOTP is unavailable", ex); }
    }

    private static String encodeBase32(byte[] data) {
        StringBuilder out = new StringBuilder();
        int buffer = 0, bits = 0;
        for (byte value : data) {
            buffer = (buffer << 8) | (value & 0xff); bits += 8;
            while (bits >= 5) { out.append(BASE32.charAt((buffer >> (bits - 5)) & 31)); bits -= 5; }
        }
        if (bits > 0) out.append(BASE32.charAt((buffer << (5 - bits)) & 31));
        return out.toString();
    }

    private static byte[] decodeBase32(String value) {
        String normalized = value.replace("=", "").toUpperCase();
        byte[] output = new byte[normalized.length() * 5 / 8];
        int buffer = 0, bits = 0, index = 0;
        for (char ch : normalized.toCharArray()) {
            int digit = BASE32.indexOf(ch);
            if (digit < 0) throw new IllegalArgumentException("Invalid Base32 MFA secret");
            buffer = (buffer << 5) | digit; bits += 5;
            if (bits >= 8) { output[index++] = (byte) ((buffer >> (bits - 8)) & 0xff); bits -= 8; }
        }
        return output;
    }

    private static String hash(String value) {
        try { return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(value.getBytes(StandardCharsets.UTF_8))); }
        catch (GeneralSecurityException ex) { throw new IllegalStateException("SHA-256 is unavailable", ex); }
    }

    private static String normalizeRecoveryCode(String code) { return code.replace("-", "").trim().toUpperCase(); }
    public record MfaSetup(String secret, String otpauthUrl) { }
}
