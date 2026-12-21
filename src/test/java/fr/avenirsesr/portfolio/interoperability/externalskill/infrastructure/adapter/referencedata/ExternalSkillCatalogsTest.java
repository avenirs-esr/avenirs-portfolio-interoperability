package fr.avenirsesr.portfolio.interoperability.externalskill.infrastructure.adapter.referencedata;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import fr.avenirsesr.portfolio.common.dependency.domain.port.input.DependencyChecker;
import fr.avenirsesr.portfolio.common.seeder.infrastructure.configuration.SeedingState;
import fr.avenirsesr.portfolio.common.skill.domain.model.enums.ESkillReferentialType;
import fr.avenirsesr.portfolio.common.testutils.BddLogger;
import fr.avenirsesr.portfolio.interoperability.externalskill.casoc.domain.port.input.CasocService;
import fr.avenirsesr.portfolio.interoperability.externalskill.casol.domain.port.input.CasolService;
import fr.avenirsesr.portfolio.interoperability.externalskill.domain.port.output.repository.ExternalSkillRepository;
import fr.avenirsesr.portfolio.interoperability.externalskill.xxi.domain.port.input.XXIService;
import org.junit.jupiter.api.Test;

class ExternalSkillCatalogsTest {

  private final ExternalSkillRepository repository = mock(ExternalSkillRepository.class);
  private final XXIService xxi = mock(XXIService.class);
  private final CasocService casoc = mock(CasocService.class);
  private final CasolService casol = mock(CasolService.class);
  private final DependencyChecker dependencyChecker = mock(DependencyChecker.class);
  private final SeedingState seedingState = new SeedingState();
  private final ExternalSkillCatalogs catalogs =
      new ExternalSkillCatalogs(repository, xxi, casoc, casol, dependencyChecker, seedingState);

  @Test
  void shouldLoadEveryCatalogInAnEmptyDatabase() {
    BddLogger.given("an empty database");
    BddLogger.when("the service starts");
    catalogs.initialize();

    BddLogger.then("the catalogs are loaded once OpenSearch answers");
    var order = inOrder(dependencyChecker, xxi, casoc, casol);
    order.verify(dependencyChecker).checkAndWait(any(), any());
    order.verify(xxi).syncSkills();
    order.verify(casoc).syncSkills();
    order.verify(casol).syncSkills();
    assertThat(seedingState.isCompleted()).isTrue();
  }

  @Test
  void shouldLeaveLoadedCatalogsUntouched() {
    BddLogger.given("a database which holds every catalog");
    when(repository.countAll(any())).thenReturn(1);

    BddLogger.when("the service restarts");
    catalogs.initialize();

    BddLogger.then("nothing is loaded again");
    verifyNoInteractions(xxi, casoc, casol, dependencyChecker);
    assertThat(seedingState.isCompleted()).isTrue();
  }

  @Test
  void shouldOnlyLoadTheMissingCatalog() {
    BddLogger.given("a database without CASOC");
    when(repository.countAll(any())).thenReturn(1);
    when(repository.countAll(ESkillReferentialType.CASOC)).thenReturn(0);

    BddLogger.when("the service starts");
    catalogs.initialize();

    BddLogger.then("only CASOC is loaded");
    verify(casoc).syncSkills();
    verify(xxi, never()).syncSkills();
    verify(casol, never()).syncSkills();
  }

  @Test
  void shouldNotReportReadyWhenACatalogCannotBeLoaded() {
    BddLogger.given("a catalog which cannot be read");
    when(xxi.syncSkills()).thenThrow(new IllegalStateException("boom"));

    BddLogger.when("the service starts");
    assertThatThrownBy(catalogs::initialize).hasMessage("boom");

    BddLogger.then("the service is not reported as ready");
    assertThat(seedingState.isCompleted()).isFalse();
  }
}
