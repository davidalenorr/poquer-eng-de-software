package com.poquer.auth;

import com.poquer.exception.BusinessException;
import java.util.regex.Pattern;

public class FormatoEmailValidador extends ValidadorLoginBase {

    private static final Pattern PADRAO_EMAIL = Pattern.compile("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$");

    @Override
    protected void executarValidacao(ContextoLogin contexto) {
        String emailNormalizado = contexto.getEmail().trim().toLowerCase();
        if (!PADRAO_EMAIL.matcher(emailNormalizado).matches()) {
            throw new BusinessException("O e-mail informado é inválido.");
        }
        contexto.setEmailNormalizado(emailNormalizado);
    }
}
