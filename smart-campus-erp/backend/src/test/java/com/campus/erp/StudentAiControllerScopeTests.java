package com.campus.erp;

import com.campus.erp.auth.AuthorizationService;
import com.campus.erp.auth.UserRole;
import com.campus.erp.student.StudentAiAssistantService;
import com.campus.erp.student.StudentAiController;
import org.junit.jupiter.api.Test;
import org.springframework.web.server.ResponseStatusException;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class StudentAiControllerScopeTests {

    @Test
    void staffMustSpecifyStudentInsteadOfSilentlySelectingFirstStudent() {
        StudentAiAssistantService assistant = mock(StudentAiAssistantService.class);
        AuthorizationService authorization = mock(AuthorizationService.class);
        when(authorization.getCurrentUserRole()).thenReturn(UserRole.ADMIN);
        StudentAiController controller = new StudentAiController(assistant, authorization);

        ResponseStatusException error = assertThrows(
                ResponseStatusException.class,
                () -> controller.ask(null, Map.of("question", "How is this student doing?"))
        );

        assertEquals(400, error.getStatusCode().value());
        verify(assistant, never()).askAssistant(org.mockito.ArgumentMatchers.any(), org.mockito.ArgumentMatchers.anyString());
    }
}

