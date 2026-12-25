package it.autoflow.proposal.service;

import it.autoflow.configuration.service.UsoConfigurazione;
import it.autoflow.proposal.entity.StatoProposta;
import it.autoflow.proposal.repository.PropostaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
class UsoConfigurazioneProposte implements UsoConfigurazione {

    private final PropostaRepository propostaRepository;

    @Override
    public boolean inPropostaInviata(Long configurazioneId) {
        return propostaRepository.existsByConfigurazione_IdAndStatoNot(configurazioneId, StatoProposta.BOZZA);
    }
}
