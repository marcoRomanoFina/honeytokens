package com.honeyTokens.honeyTokens_cli.features.common;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.same;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;

import org.junit.jupiter.api.Test;

import com.honeyTokens.honeyTokens_cli.dtos.TokenCreationContext;
import com.utils.TokenType;

class AbstractCreateCommandTest {

    static class TestCommand extends AbstractCreateCommand {
        TestCommand(List<TokenGeneratorService> services) {
            super(services);
        }

        void run(TokenType type, TokenCreationContext context) {
            execute(type, context);
        }
    }

    @Test
    void execute_delegatesToMatchingService() {
        TokenGeneratorService service = mock(TokenGeneratorService.class);
        when(service.getSupportedType()).thenReturn(TokenType.URL);

        TestCommand command = new TestCommand(List.of(service));
        TokenCreationContext context = TokenCreationContext.builder()
                .mail("a@b.com")
                .message("msg")
                .build();

        command.run(TokenType.URL, context);
        verify(service).generate(same(context));
    }

    @Test
    void execute_throwsWhenNoServiceFound() {
        TokenGeneratorService service = mock(TokenGeneratorService.class);
        when(service.getSupportedType()).thenReturn(TokenType.URL);

        TestCommand command = new TestCommand(List.of(service));
        TokenCreationContext context = TokenCreationContext.builder().build();

        assertThrows(IllegalArgumentException.class, () -> command.run(TokenType.QR, context));
    }
}
