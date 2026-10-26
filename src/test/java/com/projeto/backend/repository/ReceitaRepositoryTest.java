package com.projeto.backend.repository;

import com.projeto.backend.model.CategoriaMovimentacao;
import com.projeto.backend.model.ContaFinanceira;
import com.projeto.backend.model.Contexto;
import com.projeto.backend.model.Receita;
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
class ReceitaRepositoryTest {

    @Autowired
    private ReceitaRepository receitaRepository;

    @Autowired
    private ContaFinanceiraRepository contaFinanceiraRepository;

    private ContaFinanceira contaPadrao;

    @BeforeEach
    void setUp() {
        receitaRepository.deleteAll();
        contaFinanceiraRepository.deleteAll();

        ContaFinanceira conta = new ContaFinanceira("Conta Salário", "Santander", new BigDecimal("500.00"));
        contaPadrao = contaFinanceiraRepository.save(conta);
    }

    @Test
    @DisplayName("Deve salvar e recuperar Receita por ID")
    void deveSalvarERecuperarReceitaPorId() {
        Receita receita = new Receita(
                new BigDecimal("3500.00"),
                LocalDate.of(2026, 10, 1),
                "Salário de Outubro",
                "Salário",
                CategoriaMovimentacao.PADRAO,
                Contexto.PESSOAL,
                contaPadrao
        );

        Receita salva = receitaRepository.save(receita);
        assertNotNull(salva.getId());

        Optional<Receita> encontrada = receitaRepository.findById(salva.getId());
        assertTrue(encontrada.isPresent());
        assertEquals(new BigDecimal("3500.00"), encontrada.get().getValor());
        assertEquals("Salário de Outubro", encontrada.get().getDescricao());
        assertEquals(contaPadrao.getId(), encontrada.get().getConta().getId());
    }

    @Test
    @DisplayName("Deve buscar receitas associadas a uma ContaFinanceira")
    void deveBuscarReceitasPorContaId() {
        Receita r1 = new Receita(
                new BigDecimal("100.00"),
                LocalDate.now(),
                "Venda de item",
                "Vendas",
                CategoriaMovimentacao.PERSONALIZADA,
                Contexto.PESSOAL,
                contaPadrao
        );
        Receita r2 = new Receita(
                new BigDecimal("200.00"),
                LocalDate.now(),
                "Rendimento",
                "Investimentos",
                CategoriaMovimentacao.PADRAO,
                Contexto.PESSOAL,
                contaPadrao
        );

        receitaRepository.saveAll(List.of(r1, r2));

        List<Receita> resultado = receitaRepository.findByContaId(contaPadrao.getId());
        assertEquals(2, resultado.size());
    }

    @Test
    @DisplayName("Deve filtrar receitas por Contexto (PESSOAL ou EMPRESA)")
    void deveBuscarReceitasPorContexto() {
        Receita rPessoal = new Receita(
                new BigDecimal("500.00"),
                LocalDate.now(),
                "Presente",
                "Outros",
                CategoriaMovimentacao.PADRAO,
                Contexto.PESSOAL,
                contaPadrao
        );
        Receita rEmpresa = new Receita(
                new BigDecimal("15000.00"),
                LocalDate.now(),
                "Faturamento de Projeto",
                "Serviços",
                CategoriaMovimentacao.PERSONALIZADA,
                Contexto.EMPRESA,
                contaPadrao
        );

        receitaRepository.saveAll(List.of(rPessoal, rEmpresa));

        List<Receita> receitasEmpresa = receitaRepository.findByContexto(Contexto.EMPRESA);
        assertEquals(1, receitasEmpresa.size());
        assertEquals("Faturamento de Projeto", receitasEmpresa.get(0).getDescricao());

        List<Receita> receitasPessoal = receitaRepository.findByContexto(Contexto.PESSOAL);
        assertEquals(1, receitasPessoal.size());
        assertEquals("Presente", receitasPessoal.get(0).getDescricao());
    }

    @Test
    @DisplayName("Deve filtrar receitas por período de datas")
    void deveBuscarReceitasPorPeriodoDeDatas() {
        Receita r1 = new Receita(
                new BigDecimal("1000.00"),
                LocalDate.of(2026, 10, 10),
                "Receita 1",
                "Geral",
                CategoriaMovimentacao.PADRAO,
                Contexto.PESSOAL,
                contaPadrao
        );
        Receita r2 = new Receita(
                new BigDecimal("2000.00"),
                LocalDate.of(2026, 10, 20),
                "Receita 2",
                "Geral",
                CategoriaMovimentacao.PADRAO,
                Contexto.PESSOAL,
                contaPadrao
        );
        Receita r3 = new Receita(
                new BigDecimal("3000.00"),
                LocalDate.of(2026, 11, 5),
                "Receita 3",
                "Geral",
                CategoriaMovimentacao.PADRAO,
                Contexto.PESSOAL,
                contaPadrao
        );

        receitaRepository.saveAll(List.of(r1, r2, r3));

        List<Receita> outubro = receitaRepository.findByDataBetween(
                LocalDate.of(2026, 10, 1),
                LocalDate.of(2026, 10, 31)
        );

        assertEquals(2, outubro.size());
    }
}

