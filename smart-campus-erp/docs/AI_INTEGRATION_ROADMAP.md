# AI and biometric integration roadmap

## Current verified scope

- The application has AI/campus-assistant surfaces and provider configuration, but the presentation demo does not implement face detection or face recognition.
- AI is disabled in `.env.demo` unless an operator configures a supported local provider.
- No real student data, face images, or biometric templates are sent to an external AI service or stored by the demo.
- Any simulated recognition shown during a presentation must be labelled as simulated and must not create an attendance record without a separate explicit user action.

## Proposed provider boundary

1. `FaceDetectionService`: accepts a transient camera frame and returns detected face regions.
2. `FaceRecognitionService`: accepts a transient face region and returns candidate identity plus confidence; provider is replaceable.
3. `IdentityVerificationService`: checks confidence threshold, unknown-person policy, consent, and duplicate status.
4. `AttendanceProcessingService`: invokes the existing attendance workflow only after human verification and authorization.
5. Audit every operator decision and attendance change; retain no raw frames or biometric templates in the demo.

## Before real deployment

- Obtain institutional, legal, and student-consent approvals for biometric processing.
- Conduct a privacy impact assessment, threat model, retention policy, and access review.
- Establish liveness/anti-spoofing requirements and manual fallback.
- Validate false-accept and false-reject rates with approved, representative evaluation data.
- Keep recognition inference within institution-controlled infrastructure unless a reviewed contract and data-protection design explicitly allow otherwise.
- Separate model confidence from attendance authorization; a model result alone must never mark a student present.
- Complete hardware validation for the planned Raspberry Pi 5 camera workflow, including offline behavior and secure device identity.

No timeline or accuracy claim is made until measured and reviewed.
