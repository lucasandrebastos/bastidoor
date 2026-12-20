package com.znsk.bastidoor;

import static com.tngtech.archunit.core.domain.JavaClass.Predicates.resideInAPackage;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noMethods;

import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchRule;
import com.znsk.bastidoor.common.UseCase;

/**
 * As fronteiras do hexágono, conferidas a cada build (ADR 0011).
 *
 * <p>Num módulo só, o compilador deixa qualquer classe importar qualquer outra. Estas regras fazem o
 * papel que os módulos Maven faziam: se alguém quebrar a direção das dependências, o
 * {@code ./mvnw verify} falha e diz qual regra e qual classe.
 *
 * <p>{@code allowEmptyShould(true)} deixa a regra passar enquanto o pacote ainda está vazio.
 */
@AnalyzeClasses(packages = "com.znsk.bastidoor", importOptions = ImportOption.DoNotIncludeTests.class)
class ArquiteturaTest {

	// --- A direção das dependências: tudo aponta para o núcleo ---

	@ArchTest
	static final ArchRule nucleoNaoConheceAdapters = noClasses()
			.that().resideInAPackage("..application..")
			.should().dependOnClassesThat().resideInAPackage("..adapter..")
			.because("o núcleo não conhece quem o usa nem quem ele usa: só as portas (ADR 0001)")
			.allowEmptyShould(true);

	@ArchTest
	static final ArchRule webNaoConhecePersistencia = noClasses()
			.that().resideInAPackage("..adapter.in..")
			.should().dependOnClassesThat().resideInAPackage("..adapter.out..")
			.because("o adapter web fala com o núcleo pelas portas de entrada, nunca direto com o banco")
			.allowEmptyShould(true);

	@ArchTest
	static final ArchRule persistenciaNaoConheceWeb = noClasses()
			.that().resideInAPackage("..adapter.out..")
			.should().dependOnClassesThat().resideInAPackage("..adapter.in..")
			.because("adapters de saída não sabem de onde veio a requisição")
			.allowEmptyShould(true);

	// --- O modelo de domínio fica limpo (ADR 0012) ---

	@ArchTest
	static final ArchRule modeloSemFrameworks = noClasses()
			.that().resideInAPackage("..application.domain.model..")
			.should().dependOnClassesThat().resideInAnyPackage(
					"jakarta.persistence..", "org.hibernate..", "org.springframework..",
					"tools.jackson..", "com.fasterxml.jackson..")
			.because("o modelo guarda as regras e não pode ser moldado pelo banco nem pelo JSON")
			.allowEmptyShould(true);

	@ArchTest
	static final ArchRule modeloNaoConheceServicosNemPortas = noClasses()
			.that().resideInAPackage("..application.domain.model..")
			.should().dependOnClassesThat().resideInAnyPackage("..application.domain.service..", "..application.port..")
			.because("o modelo é o centro: serviços e portas dependem dele, nunca o contrário")
			.allowEmptyShould(true);

	@ArchTest
	static final ArchRule modeloSemSettersPublicos = noMethods()
			.that().areDeclaredInClassesThat().resideInAPackage("..application.domain.model..")
			.and().arePublic()
			.should().haveNameMatching("set[A-Z].*")
			.because("o estado muda por métodos com nome do negócio, como adiar(), que aplicam as regras")
			.allowEmptyShould(true);

	@ArchTest
	static final ArchRule nucleoSemPersistencia = noClasses()
			.that().resideInAPackage("..application..")
			.should().dependOnClassesThat().resideInAnyPackage("jakarta.persistence..", "org.springframework.data..")
			.because("portas de saída usam tipos do núcleo, nunca entidades JPA nem Page e Pageable")
			.allowEmptyShould(true);

	// --- Cada peça no seu lugar ---

	@ArchTest
	static final ArchRule casosDeUsoNoLugarCerto = classes()
			.that().implement(resideInAPackage("..application.port.in.."))
			.should().beAnnotatedWith(UseCase.class)
			.andShould().resideInAPackage("..application.domain.service..")
			.because("quem implementa uma porta de entrada é um serviço de caso de uso")
			.allowEmptyShould(true);

}
