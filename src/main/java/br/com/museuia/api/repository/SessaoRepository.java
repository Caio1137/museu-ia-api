package br.com.museuia.api.repository;

import br.com.museuia.api.model.Sessao;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SessaoRepository extends JpaRepository<Sessao, UUID> {
}
