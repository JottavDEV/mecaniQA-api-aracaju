package br.com.mecaniQA.api.mapper;

import org.springframework.stereotype.Component;
import br.com.mecaniQA.api.dto.ServicoRequestDTO;
import br.com.mecaniQA.api.dto.ServicoResponseDTO;
import br.com.mecaniQA.api.model.Servico;

// DTO <-> modelo de Serviço.
@Component
public class ServicoMapper {


    // ===================== DTO -> MODEL =====================
    public Servico paraModel(ServicoRequestDTO dto) {
        Servico servico = new Servico();
        servico.setNomeServico(dto.getNomeServico());
        servico.setDescricaoServico(dto.getDescricaoServico());
        servico.setTempoEstimadoMinutos(dto.getTempoEstimadoMinutos());
        servico.setCustoTabelado(dto.getCustoTabelado());
        return servico;
    }

    // ===================== MODEL -> DTO =====================
    public ServicoResponseDTO paraResponseDTO(Servico servico) {
        ServicoResponseDTO dto = new ServicoResponseDTO();
        dto.setCodigoServico(servico.getCodigoServico());
        dto.setNomeServico(servico.getNomeServico());
        dto.setDescricaoServico(servico.getDescricaoServico());
        dto.setTempoEstimadoMinutos(servico.getTempoEstimadoMinutos());
        dto.setCustoTabelado(servico.getCustoTabelado());
        dto.setDataCriacao(servico.getDataCriacao());
        dto.setDataAtualizacao(servico.getDataAtualizacao());
        return dto;
    }
}
