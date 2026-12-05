package com.poquer.service;

import com.poquer.auth.CadeiaValidacaoLogin;
import com.poquer.dto.request.CadastroJogadorRequest;
import com.poquer.dto.request.LoginRequest;
import com.poquer.dto.response.CadastroJogadorResponse;
import com.poquer.dto.response.ConsultaSaldoResponse;
import com.poquer.dto.response.LoginResponse;
import com.poquer.exception.BusinessException;
import com.poquer.exception.EmailJaCadastradoException;
import com.poquer.exception.RecursoNaoEncontradoException;
import com.poquer.model.Jogador;
import com.poquer.repository.JogadorRepository;
import com.poquer.saldo.CadeiaValidacaoConsultaSaldo;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class JogadorService {

    private final JogadorRepository jogadorRepository;
    private final CadeiaValidacaoLogin cadeiaValidacaoLogin;
    private final CadeiaValidacaoConsultaSaldo cadeiaValidacaoConsultaSaldo;

    public JogadorService(JogadorRepository jogadorRepository) {
        this(jogadorRepository, new CadeiaValidacaoLogin(jogadorRepository),
                new CadeiaValidacaoConsultaSaldo(jogadorRepository));
    }

    public JogadorService(
            JogadorRepository jogadorRepository,
            CadeiaValidacaoLogin cadeiaValidacaoLogin) {
        this(jogadorRepository, cadeiaValidacaoLogin, new CadeiaValidacaoConsultaSaldo(jogadorRepository));
    }

    @Autowired
    public JogadorService(
            JogadorRepository jogadorRepository,
            CadeiaValidacaoLogin cadeiaValidacaoLogin,
            CadeiaValidacaoConsultaSaldo cadeiaValidacaoConsultaSaldo) {
        this.jogadorRepository = jogadorRepository;
        this.cadeiaValidacaoLogin = cadeiaValidacaoLogin;
        this.cadeiaValidacaoConsultaSaldo = cadeiaValidacaoConsultaSaldo;
    }

    @Transactional
    public CadastroJogadorResponse cadastrar(CadastroJogadorRequest request) {
        String emailFormatado = request.email().trim().toLowerCase();

        if (jogadorRepository.existsByEmail(emailFormatado)) {
            throw new EmailJaCadastradoException(emailFormatado);
        }

        Jogador novoJogador = new Jogador(
                request.nome().trim(),
                emailFormatado,
                request.senha()
        );

        Jogador jogadorSalvo = jogadorRepository.save(novoJogador);
        return new CadastroJogadorResponse(jogadorSalvo.getId());
    }

    @Transactional(readOnly = true)
    public LoginResponse login(LoginRequest request) {
        if (request == null) {
            throw new BusinessException("E-mail e senha são obrigatórios.");
        }

        Jogador jogador = cadeiaValidacaoLogin.autenticar(request.email(), request.senha());
        return new LoginResponse(
                true,
                "Login realizado com sucesso.",
                jogador.getId(),
                jogador.getNome(),
                jogador.getEmail(),
                jogador.getSaldo());
    }

    @Transactional(readOnly = true)
    public Jogador buscarPorId(Long id) {
        return jogadorRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException(
                        String.format("Jogador com id %d não foi encontrado.", id)));
    }

    @Transactional(readOnly = true)
    public ConsultaSaldoResponse consultarSaldo(Long id) {
        Jogador jogador = cadeiaValidacaoConsultaSaldo.buscarJogador(id);
        return new ConsultaSaldoResponse(jogador.getId(), jogador.getNome(), jogador.getSaldo());
    }

    @Transactional(readOnly = true)
    public List<Jogador> listarTodos() {
        return jogadorRepository.findAll();
    }
}
