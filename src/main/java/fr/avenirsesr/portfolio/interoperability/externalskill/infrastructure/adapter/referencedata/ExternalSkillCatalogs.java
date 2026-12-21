package fr.avenirsesr.portfolio.interoperability.externalskill.infrastructure.adapter.referencedata;

import fr.avenirsesr.portfolio.common.dataset.ReferenceData;
import fr.avenirsesr.portfolio.common.dependency.domain.port.input.DependencyChecker;
import fr.avenirsesr.portfolio.common.seeder.infrastructure.configuration.SeedingState;
import fr.avenirsesr.portfolio.common.skill.domain.model.enums.ESkillReferentialType;
import fr.avenirsesr.portfolio.interoperability.externalskill.casoc.domain.port.input.CasocService;
import fr.avenirsesr.portfolio.interoperability.externalskill.casol.domain.port.input.CasolService;
import fr.avenirsesr.portfolio.interoperability.externalskill.domain.port.output.repository.ExternalSkillRepository;
import fr.avenirsesr.portfolio.interoperability.externalskill.xxi.domain.port.input.XXIService;
import java.util.EnumMap;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * The national catalogs shipped with the service: XXI, CASOC and CASOL. Each one is loaded once,
 * when the database holds none of its skills, so that the identifiers of the skills never change.
 *
 * <p>ROME 4 has its own import job.
 */
@Slf4j
@Component
@RequiredArgsConstructor
class ExternalSkillCatalogs implements ReferenceData {

  private final ExternalSkillRepository externalSkillRepository;
  private final XXIService xxiService;
  private final CasocService casocService;
  private final CasolService casolService;
  private final DependencyChecker dependencyChecker;
  private final SeedingState seedingState;

  @Value("${opensearch.health.url}")
  private String openSearchHealthUrl;

  @Override
  public void initialize() {
    Map<ESkillReferentialType, Runnable> missing = new EnumMap<>(ESkillReferentialType.class);
    missing.put(ESkillReferentialType.XXI, xxiService::syncSkills);
    missing.put(ESkillReferentialType.CASOC, casocService::syncSkills);
    missing.put(ESkillReferentialType.CASOL, casolService::syncSkills);
    missing.keySet().removeIf(type -> externalSkillRepository.countAll(type) > 0);

    if (!missing.isEmpty()) {
      log.info("Loading the catalogs {}", missing.keySet());
      dependencyChecker.checkAndWait("OpenSearch", openSearchHealthUrl);
      missing.values().forEach(Runnable::run);
    }
    seedingState.markCompleted();
  }
}
