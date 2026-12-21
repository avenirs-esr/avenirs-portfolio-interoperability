package fr.avenirsesr.portfolio.interoperability.externalskill.casol.domain.service;

import fr.avenirsesr.portfolio.common.skill.domain.model.enums.ESkillKind;
import fr.avenirsesr.portfolio.common.skill.domain.model.enums.ESkillReferentialType;
import fr.avenirsesr.portfolio.interoperability.externalskill.casol.domain.model.Competence;
import fr.avenirsesr.portfolio.interoperability.externalskill.casol.domain.port.input.CasolService;
import fr.avenirsesr.portfolio.interoperability.externalskill.domain.model.ExternalSkill;
import fr.avenirsesr.portfolio.interoperability.externalskill.domain.model.ExternalSkillCategory;
import fr.avenirsesr.portfolio.interoperability.externalskill.domain.port.output.OpenSearchIndex;
import fr.avenirsesr.portfolio.interoperability.externalskill.domain.port.output.repository.ExternalSkillRepository;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RequiredArgsConstructor
public class CasolServiceImpl implements CasolService {
  private final CompetenceReader competenceReader;
  private final OpenSearchIndex openSearchIndex;
  private final ExternalSkillRepository externalSkillRepository;

  @Override
  public List<ExternalSkill> syncSkills() {
    var competences = competenceReader.readCompetences();
    var categories = new ArrayList<ExternalSkillCategory>();
    var externalSkills =
        competences.stream()
            .map(
                competence ->
                    ExternalSkill.create(
                        UUID.randomUUID(),
                        competence.libelle(),
                        String.valueOf(competence.id()),
                        buildCategory(competence, categories),
                        ESkillReferentialType.CASOL))
            .toList();

    externalSkillRepository.saveAll(externalSkills);
    openSearchIndex.indexAll(externalSkills);
    log.info("{} External skills from CASOL saved and indexed", externalSkills.size());
    return externalSkills;
  }

  private ExternalSkillCategory buildCategory(
      Competence competence, ArrayList<ExternalSkillCategory> categories) {
    var externalSkillCategory =
        ExternalSkillCategory.of(competence.category().libelle(), null, ESkillKind.DOMAIN);

    var categoryToSave =
        categories.stream()
            .filter(c -> c.uniqHash() == externalSkillCategory.uniqHash())
            .findFirst()
            .orElse(externalSkillCategory);

    if (categoryToSave.equals(externalSkillCategory)) {
      categories.add(externalSkillCategory);
    }
    return categoryToSave;
  }
}
