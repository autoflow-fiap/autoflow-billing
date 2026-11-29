package com.autoflowbilling.application.exception;

public class AcompanhamentoPublicoNaoEncontradoException
        extends RuntimeException {

    public AcompanhamentoPublicoNaoEncontradoException() {
        super("Acompanhamento público não encontrado");
    }
}