package com.projeto.backend.repository;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.dao.DataIntegrityViolationException;
import com.projeto.backend.AbstractIntegrationTest;
import com.projeto.backend.model.ContaFinanceira;
import com.projeto.backend.model.Contexto;
import com.projeto.backend.model.User;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class ContaFinanceiraRepositoryTest extends AbstractIntegrationTest {

    @Autowired
    private ContaFinanceiraRepository contaFinanceiraRepository;

    @Autowired
    private UserRepository userRepository;

    static ContaFinanceira novaConta(User user) {
        ContaFinanceira conta = new ContaFinanceira();
        conta.setNome("Conta Corrente");
        conta.setInstituicao("Banco do Brasil");
        conta.setSaldoInicial(new BigDecimal("1000.00"));
        conta.setContexto(Contexto.PESSOAL);
        conta.setUser(user);
        return conta;
    }

    static User novoUsuario() {
        return new User("12345678901", "Maria Silva",
                "$2a$10$abcdefghijklmnopqrstuuABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789AB",
                "maria@example.com", null);
    }

    @Test
    void deveSalvarBuscarERemoverContaFinanceira() {
        User user = userRepository.saveAndFlush(novoUsuario());

        ContaFinanceira salva = contaFinanceiraRepository.saveAndFlush(novaConta(user));

        assertThat(salva.getId()).isNotNull();

        ContaFinanceira buscada = contaFinanceiraRepository.findById(salva.getId()).orElseThrow();
        assertThat(buscada.getNome()).isEqualTo("Conta Corrente");
        assertThat(buscada.getContexto()).isEqualTo(Contexto.PESSOAL);
        assertThat(buscada.getUser().getId()).isEqualTo(user.getId());

        assertThat(contaFinanceiraRepository.findAllByUser_Id(user.getId())).containsExactly(buscada);
        assertThat(contaFinanceiraRepository.findByIdAndUser_Id(salva.getId(), user.getId())).isPresent();
        assertThat(contaFinanceiraRepository.findByIdAndUser_Id(salva.getId(), java.util.UUID.randomUUID())).isEmpty();

        contaFinanceiraRepository.delete(buscada);
        assertThat(contaFinanceiraRepository.findById(salva.getId())).isEmpty();
    }

    @Test
    void devePermitirContaSemInstituicao() {
        ContaFinanceira conta = novaConta(userRepository.saveAndFlush(novoUsuario()));
        conta.setInstituicao(null);

        assertThat(contaFinanceiraRepository.saveAndFlush(conta).getInstituicao()).isNull();
    }

    @Test
    void deveRejeitarContaSemUsuario() {
        assertThrows(DataIntegrityViolationException.class,
                () -> contaFinanceiraRepository.saveAndFlush(novaConta(null)));
    }
}
