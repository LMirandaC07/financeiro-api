package com.luis.financeiro.service;

import com.luis.financeiro.dto.ResumoResponse;
import com.luis.financeiro.dto.TransacaoRequest;
import com.luis.financeiro.model.Transacao;
import com.luis.financeiro.model.TipoTransacao;
import com.luis.financeiro.model.Usuario;
import com.luis.financeiro.repository.TransacaoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
public class TransacaoService {

    private final TransacaoRepository transacaoRepository;

    public Transacao criar(TransacaoRequest request, Usuario usuario) {
        Transacao transacao = new Transacao();
        transacao.setDescricao(request.getDescricao());
        transacao.setValor(request.getValor());
        transacao.setData(request.getData());
        transacao.setTipo(request.getTipo());
        transacao.setCategoria(request.getCategoria());
        transacao.setUsuario(usuario);
        return transacaoRepository.save(transacao);
    }

    public List<Transacao> listarPorUsuario(Long usuarioId) {
        return transacaoRepository.findByUsuarioId(usuarioId);
    }

    private Transacao buscarPorId(Long id, Long usuarioId) {
        return transacaoRepository.findByIdAndUsuarioId(id, usuarioId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Transação não encontrada"));
    }

    @Transactional
    public Transacao atualizar(Long id, Long usuarioId, TransacaoRequest request) {
        Transacao transacao = buscarPorId(id, usuarioId);
        transacao.setDescricao(request.getDescricao());
        transacao.setValor(request.getValor());
        transacao.setData(request.getData());
        transacao.setTipo(request.getTipo());
        transacao.setCategoria(request.getCategoria());
        return transacaoRepository.save(transacao);
    }

    @Transactional
    public void deletar(Long id, Long usuarioId) {
        transacaoRepository.delete(buscarPorId(id, usuarioId));
    }

    public ResumoResponse resumo(Long usuarioId) {
        BigDecimal receitas = transacaoRepository.somarPorTipo(usuarioId, TipoTransacao.RECEITA);
        BigDecimal despesas = transacaoRepository.somarPorTipo(usuarioId, TipoTransacao.DESPESA);
        BigDecimal saldo = receitas.subtract(despesas);
        return new ResumoResponse(receitas, despesas, saldo);
    }
}
