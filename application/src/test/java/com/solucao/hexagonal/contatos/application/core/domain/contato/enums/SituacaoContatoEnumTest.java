package com.solucao.hexagonal.contatos.application.core.domain.contato.enums;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowable;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class SituacaoContatoEnumTest {

	@DisplayName("Given description in any case When fromDescription Then return matching enum")
	@Test
	void givenDescriptionInAnyCaseWhenFromDescriptionThenReturnMatchingEnum() {
		final var actual = SituacaoContatoEnum.fromDescription("ativo");

		verifyGivenDescriptionInAnyCaseWhenFromDescriptionThenReturnMatchingEnum(actual);
	}

	private void verifyGivenDescriptionInAnyCaseWhenFromDescriptionThenReturnMatchingEnum(
			final SituacaoContatoEnum actual) {
		assertThat(actual).isEqualTo(SituacaoContatoEnum.ATIVO);
	}

	@DisplayName("Given unknown description When fromDescription Then throw illegal argument")
	@Test
	void givenUnknownDescriptionWhenFromDescriptionThenThrowIllegalArgument() {
		final var actual = catchThrowable(() -> SituacaoContatoEnum.fromDescription("desconhecido"));

		verifyGivenUnknownDescriptionWhenFromDescriptionThenThrowIllegalArgument(actual);
	}

	private void verifyGivenUnknownDescriptionWhenFromDescriptionThenThrowIllegalArgument(final Throwable actual) {
		assertThat(actual).isInstanceOf(IllegalArgumentException.class)
				.hasMessage("Situação de contato desconhecida: desconhecido");
	}

}
