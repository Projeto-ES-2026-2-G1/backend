package com.projeto.backend.repository;

import static org.assertj.core.api.Assertions.assertThat;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import com.projeto.backend.model.ContaFinanceira;
import com.projeto.backend.model.ContextoContexto;
import com.projeto.backend.model.CategoriaMovimentacao;
import com.projeto.backend.model.TipoCategoria;
import com.projeto.backend.model.Despesa;

@DataJpaTest
class DespesaRepositoryTest {

    @Autowired
    private DespesaRepository despesaRepository;

    @Autowired
    private ContaFinanceiraRepository contaFinanceiraRepository;

    @Test
    void deveSalvarBuscarERemoverDespesa() {
        ContaFinanceira conta = new ContaFinanceira();
        conta.setNome("Conta Corrente");
        conta.setInstituicao("Banco do Brasil");
        conta.setSaldoInicial(new BigDecimal("1000.00"));
        conta = contaFinanceiraRepository.save(conta);

        Despesa despesa = new Despesa();
        despesa.setValor(new BigDecimal("150.00"));
        despesa.setData(LocalDate.of(2026, 1, 15));
        despesa.setDescricao("Supermercado");
        despesa.setCategoria(CategoriaMovimentacao.PADRAO);
        despesa.setContexto(ContextoContexto.PESSOAL);
        despesa.setTipoCategoria(TipoCategoria.SAIDA);
        despesa.setFormaPagamento("PIX");
        despesa.setConta(conta);

        Despesa salva = despesaRepository.save(despesa);

        assertThat(salva.getId()).isNotNull();

        Despesa buscada = despesaRepository.findById(salva.getId()).orElse(null);
        assertThat(buscada).isNotNull();
        assertThat(buscada.getDescricao()).isEqualTo("Supermercado");
        assertThat(buscada.getFormaPagamento()).isEqualTo("PIX");
        assertThat(buscada.getConta().getId()).isEqualTo(conta.getId());

        despesaRepository.delete(buscada);
        assertThat(despesaRepository.findById(salva.getId())).isEmpty();
    }

    @Test
    void deveBuscarDespesasPorContaId() {
        ContaFinanceira conta = new ContaFinanceira();
        conta.setNome("Conta Corrente");
        conta.setInstituicao("Banco do Brasil");
        conta.setSaldoInicial(new BigDecimal("1000.00"));
        conta = contaFinanceiraRepository.save(conta);

        Despesa despesa = new Despesa();
        despesa.setValor(new BigDecimal("150.00"));
        despesa.setData(LocalDate.of(2026, 1, 15));
        despesa.setDescricao("Supermercado");
        despesa.setCategoria(CategoriaMovimentacao.PADRAO);
        despesa.setContexto(ContextoContexto.PESSOAL);
        despesa.setTipoCategoria(TipoCategoria.SAIDA);
        despesa.setFormaPagamento("PIX");
        despesa.setConta(conta);
        despesaRepository.save(despesa);

        List<Despesa> despesas = despesaRepository.findByContaId(conta.getId());

        assertThat(despesas).hasSize(1);
        assertThat(despesas.get(0).getDescricao()).isEqualTo("Supermercado");
    }

    @Test
    void deveBuscarDespesasPorContexto() {
        ContaFinanceira conta = new ContaFinanceira();
        conta.setNome("Conta Corrente");
        conta.setInstituicao("Banco do Brasil");
        conta.setSaldoInicial(new BigDecimal("1000.00"));
        conta = contaFinanceiraRepository.save(conta);

        Despesa despesa = new Despesa();
        despesa.setValor(new BigDecimal("150.00"));
        despesa.setData(LocalDate.of(2026, 1, 15));
        despesa.setDescricao("Supermercado");
        despesa.setCategoria(CategoriaMovimentacao.PADRAO);
        despesa.setContexto(ContextoContexto.PESSOAL);
        despesa.setTipoCategoria(TipoCategoria.SAIDA);
        despesa.setFormaPagamento("PIX");
        despesa.setConta(conta);
        despesaRepository.save(despesa);

        List<Despesa> despesas = despesaRepository.findByContexto(ContextoContexto.PESSOAL);

        assertThat(despesas).hasSize(1);
        assertThat(despesas.get(0).getContexto()).isEqualTo(ContextoContexto.PESSOAL);
    }

    @Test
    void deveBuscarDespesasPorIntervaloDeDatas() {
        ContaFinanceira conta = new ContaFinanceira();
        conta.setNome("Conta Corrente");
        conta.setInstituicao("Banco do Brasil");
        conta.setSaldoInicial(new BigDecimal("1000.00"));
        conta = contaFinanceiraRepository.save(conta);

        Despesa despesa = new Despesa();
        despesa.setValor(new BigDecimal("150.00"));
        despesa.setData(LocalDate.of(2026, 1, 15));
        despesa.setDescricao("Supermercado");
        despesa.setCategoria(CategoriaMovimentacao.PADRAO);
        despesa.setContexto(ContextoContexto.PESSOAL);
        despesa.setTipoCategoria(TipoCategoria.SAIDA);
        despesa.setFormaPagamento("PIX");
        despesa.setConta(conta);
        despesaRepository.save(despesa);

        List<Despesa> despesas = despesaRepository.findByDataBetween(
                LocalDate.of(2026, 1, 1), LocalDate.of(2026, 1, 31));

        assertThat(despesas).hasSize(1);
        assertThat(despesas.get(0).getData()).isEqualTo(LocalDate.of(2026, 1, 15));
    }
}
