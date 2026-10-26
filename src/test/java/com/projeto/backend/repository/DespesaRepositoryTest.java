package com.projeto.backend.repository;

import com.projeto.backend.model.CategoriaMovimentacao;
import com.projeto.backend.model.ContaFinanceira;
import com.projeto.backend.model.Contexto;
import com.projeto.backend.model.Despesa;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
class DespesaRepositoryTest {

    @Autowired
    private DespesaRepository despesaRepository;

    @Autowired
    private ContaFinanceiraRepository contaFinanceiraRepository;

    private ContaFinanceira contaPadrao;

    @BeforeEach
    void setUp() {
        despesaRepository.deleteAll();
        contaFinanceiraRepository.deleteAll();

        ContaFinanceira conta = new ContaFinanceira("Conta Corrente", "Bradesco", new BigDecimal("2000.00"));
        contaPadrao = contaFinanceiraRepository.save(conta);
    }

    @Test
    @DisplayName("Deve salvar e recuperar Despesa com forma de pagamento")
    void deveSalvarERecuperarDespesaPorId() {
        Despesa despesa = new Despesa(
                new BigDecimal("89.90"),
                LocalDate.of(2026, 10, 15),
                "Supermercado Semanal",
                "Alimentação",
                CategoriaMovimentacao.PADRAO,
                Contexto.PESSOAL,
                contaPadrao,
                "DEBITO"
        );

        Despesa salva = despesaRepository.save(despesa);
        assertNotNull(salva.getId());

        Optional<Despesa> encontrada = despesaRepository.findById(salva.getId());
        assertTrue(encontrada.isPresent());
        assertEquals(new BigDecimal("89.90"), encontrada.get().getValor());
        assertEquals("Supermercado Semanal", encontrada.get().getDescricao());
        assertEquals("DEBITO", encontrada.get().getFormaPagamento());
        assertEquals(contaPadrao.getId(), encontrada.get().getConta().getId());
    }

    @Test
    @DisplayName("Deve buscar despesas por ContaFinanceira")
    void deveBuscarDespesasPorContaId() {
        Despesa d1 = new Despesa(
                new BigDecimal("50.00"),
                LocalDate.now(),
                "Farmácia",
                "Saúde",
                CategoriaMovimentacao.PADRAO,
                Contexto.PESSOAL,
                contaPadrao,
                "DINHEIRO"
        );
        Despesa d2 = new Despesa(
                new BigDecimal("120.00"),
                LocalDate.now(),
                "Combustível",
                "Transporte",
                CategoriaMovimentacao.PADRAO,
                Contexto.PESSOAL,
                contaPadrao,
                "CARTAO_CREDITO"
        );

        despesaRepository.saveAll(List.of(d1, d2));

        List<Despesa> resultado = despesaRepository.findByContaId(contaPadrao.getId());
        assertEquals(2, resultado.size());
    }

    @Test
    @DisplayName("Deve filtrar despesas por Contexto")
    void deveBuscarDespesasPorContexto() {
        Despesa dPessoal = new Despesa(
                new BigDecimal("30.00"),
                LocalDate.now(),
                "Cinema",
                "Lazer",
                CategoriaMovimentacao.PADRAO,
                Contexto.PESSOAL,
                contaPadrao,
                "PIX"
        );
        Despesa dEmpresa = new Despesa(
                new BigDecimal("1200.00"),
                LocalDate.now(),
                "Servidor AWS",
                "Infraestrutura",
                CategoriaMovimentacao.PERSONALIZADA,
                Contexto.EMPRESA,
                contaPadrao,
                "CARTAO_CREDITO"
        );

        despesaRepository.saveAll(List.of(dPessoal, dEmpresa));

        List<Despesa> despesasEmpresa = despesaRepository.findByContexto(Contexto.EMPRESA);
        assertEquals(1, despesasEmpresa.size());
        assertEquals("Servidor AWS", despesasEmpresa.get(0).getDescricao());
    }

    @Test
    @DisplayName("Deve filtrar despesas por período de datas")
    void deveBuscarDespesasPorPeriodoDeDatas() {
        Despesa d1 = new Despesa(
                new BigDecimal("40.00"),
                LocalDate.of(2026, 10, 5),
                "Despesa 1",
                "Geral",
                CategoriaMovimentacao.PADRAO,
                Contexto.PESSOAL,
                contaPadrao,
                "PIX"
        );
        Despesa d2 = new Despesa(
                new BigDecimal("60.00"),
                LocalDate.of(2026, 10, 25),
                "Despesa 2",
                "Geral",
                CategoriaMovimentacao.PADRAO,
                Contexto.PESSOAL,
                contaPadrao,
                "PIX"
        );
        Despesa d3 = new Despesa(
                new BigDecimal("80.00"),
                LocalDate.of(2026, 11, 2),
                "Despesa 3",
                "Geral",
                CategoriaMovimentacao.PADRAO,
                Contexto.PESSOAL,
                contaPadrao,
                "PIX"
        );

        despesaRepository.saveAll(List.of(d1, d2, d3));

        List<Despesa> outubro = despesaRepository.findByDataBetween(
                LocalDate.of(2026, 10, 1),
                LocalDate.of(2026, 10, 31)
        );

        assertEquals(2, outubro.size());
    }
}

