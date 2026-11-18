package com.projeto.backend.repository;

import static org.assertj.core.api.Assertions.assertThat;
import java.math.BigDecimal;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import com.projeto.backend.AbstractIntegrationTest;
import com.projeto.backend.model.TipoCategoria;
import com.projeto.backend.model.ContaFinanceira;
import com.projeto.backend.model.Contexto;
import com.projeto.backend.model.Receita;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class ReceitaRepositoryTest extends AbstractIntegrationTest {

    @Autowired
    private ReceitaRepository receitaRepository;

    @Autowired
    private ContaFinanceiraRepository contaFinanceiraRepository;

    @Autowired
    private UserRepository userRepository;

    @Test
    void deveSalvarBuscarEFiltrarReceita() {
        ContaFinanceira conta = contaFinanceiraRepository.saveAndFlush(ContaFinanceiraRepositoryTest.novaConta(
                userRepository.saveAndFlush(ContaFinanceiraRepositoryTest.novoUsuario())));

        Receita receita = new Receita();
        receita.setValor(new BigDecimal("500.00"));
        receita.setData(LocalDate.of(2026, 1, 10));
        receita.setDescricao("Freelance");
        receita.setCategoria("Freelance");
        receita.setTipoCategoria(TipoCategoria.PADRAO);
        receita.setContexto(Contexto.EMPRESA);
        receita.setConta(conta);

        Receita salva = receitaRepository.saveAndFlush(receita);

        assertThat(salva.getId()).isNotNull();
        assertThat(receitaRepository.findByContaId(conta.getId())).hasSize(1);
        assertThat(receitaRepository.findByConta_User_IdAndContexto(conta.getUser().getId(), Contexto.EMPRESA)).hasSize(1);
        assertThat(receitaRepository.findByConta_IdAndDataBetween(
                conta.getId(), LocalDate.of(2026, 1, 1), LocalDate.of(2026, 1, 31))).hasSize(1);

        receitaRepository.delete(salva);
        assertThat(receitaRepository.findById(salva.getId())).isEmpty();
    }
}
