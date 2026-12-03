package br.com.mecaniQA.api.repository;

import br.com.mecaniQA.api.model.Servico;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface ServicoRepository extends JpaRepository<Servico, Long> {
    List<Servico> findAllByOrderByCodigoServicoAsc();
}
