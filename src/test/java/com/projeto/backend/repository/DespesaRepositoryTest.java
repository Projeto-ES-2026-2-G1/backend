package com.projeto.backend.repository;

import static org.assertj.core.api.Assertions.assertThat;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import com.projeto.backend.AbstractIntegrationTest;
import com.projeto.backend.model.TipoCategoria;
import com.projeto.backend.model.ContaFinanceira;
import com.projeto.backend.model.Contexto;
import com.projeto.backend.model.Despesa;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class DespesaRepositoryTest extends AbstractIntegrationTest {

    @Autowired
    private DespesaRepository despesaRepository;

    @Autowired
    private ContaFinanceiraRepository contaFinanceiraRepository;

    @Autowired
    private UserRepository userRepository;

    private ContaFinanceira conta;

    @BeforeEach
    void setUp() {
        conta = contaFinanceiraRepository.saveAndFlush(ContaFinanceiraRepositoryTest.novaConta(
                userRepository.saveAndFlush(ContaFinanceiraRepositoryTest.novoUsuario())));
    }

    private Despesa salvarDespesa() {
        Despesa despesa = new Despesa();
        despesa.setValor(new BigDecimal("150.00"));
        despesa.setData(LocalDate.of(2026, 1, 15));
        despesa.setDescricao("Supermercado");
        despesa.setCategoria("Mercado");
        despesa.setTipoCategoria(TipoCategoria.PADRAO);
        despesa.setContexto(Contexto.PESSOAL);
        despesa.setFormaPagamento("PIX");
        despesa.setConta(conta);
        return despesaRepository.saveAndFlush(despesa);
    }

    @Test
    void deveSalvarBuscarERemoverDespesa() {
        Despesa salva = salvarDespesa();

        assertThat(salva.getId()).isNotNull();

        Despesa buscada = despesaRepository.findById(salva.getId()).orElseThrow();
        assertThat(buscada.getDescricao()).isEqualTo("Supermercado");
        assertThat(buscada.getFormaPagamento()).isEqualTo("PIX");
        assertThat(buscada.getConta().getId()).isEqualTo(conta.getId());

        despesaRepository.delete(buscada);
        assertThat(despesaRepository.findById(salva.getId())).isEmpty();
    }

    @Test
    void deveBuscarDespesasPorContaId() {
        salvarDespesa();

        List<Despesa> despesas = despesaRepository.findByContaId(conta.getId());

        assertThat(despesas).hasSize(1);
        assertThat(despesas.get(0).getDescricao()).isEqualTo("Supermercado");
    }

    @Test
    void deveBuscarDespesasPorContexto() {
        salvarDespesa();

        UUID userId = conta.getUser().getId();

        assertThat(despesaRepository.findByConta_User_IdAndContexto(userId, Contexto.PESSOAL)).hasSize(1);
        assertThat(despesaRepository.findByConta_User_IdAndContexto(userId, Contexto.EMPRESA)).isEmpty();
        assertThat(despesaRepository.findByConta_User_IdAndContexto(UUID.randomUUID(), Contexto.PESSOAL)).isEmpty();
    }

    @Test
    void deveBuscarDespesasPorIntervaloDeDatas() {
        salvarDespesa();

        List<Despesa> despesas = despesaRepository.findByConta_IdAndDataBetween(
                conta.getId(), LocalDate.of(2026, 1, 1), LocalDate.of(2026, 1, 31));

        assertThat(despesas).hasSize(1);
        assertThat(despesas.get(0).getData()).isEqualTo(LocalDate.of(2026, 1, 15));
        assertThat(despesaRepository.findByConta_IdAndDataBetween(
                conta.getId() + 1, LocalDate.of(2026, 1, 1), LocalDate.of(2026, 1, 31))).isEmpty();
    }
}
