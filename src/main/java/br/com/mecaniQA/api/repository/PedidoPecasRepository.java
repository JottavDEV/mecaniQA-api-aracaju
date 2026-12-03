package br.com.mecaniQA.api.repository;

import br.com.mecaniQA.api.model.PedidoPecas;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface PedidoPecasRepository extends JpaRepository<PedidoPecas, Long> {
    List<PedidoPecas> findAllByOrderByCodigoPedidoAsc();

    boolean existsByItens_Peca_CodigoSKU(Long codigoSKU);
}
