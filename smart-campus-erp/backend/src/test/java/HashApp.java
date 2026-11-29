public class HashApp {
    public static void main(String[] args) {
        org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder encoder = 
            new org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder();
        System.out.println("admin123=" + encoder.encode("admin123"));
        System.out.println("faculty123=" + encoder.encode("faculty123"));
        System.out.println("student123=" + encoder.encode("student123"));
    }
}

