package br.com.mecaniQA.api.repository;

import br.com.mecaniQA.api.model.OrdemServico;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface OrdemServicoRepository extends JpaRepository<OrdemServico, Long> {
    List<OrdemServico> findAllByOrderByCodigoOSAsc();

    boolean existsByServicos_CodigoServico(Long codigoServico);
}
