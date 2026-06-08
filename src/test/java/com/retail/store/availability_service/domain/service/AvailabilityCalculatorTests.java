package com.retail.store.availability_service.domain.service;

import static com.retail.store.availability_service.domain.model.AvailabilityReason.INSUFFICIENT_DATA;
import static com.retail.store.availability_service.domain.model.AvailabilityReason.LOGISTIC_INCIDENT;
import static com.retail.store.availability_service.domain.model.AvailabilityReason.LOW_STOCK;
import static com.retail.store.availability_service.domain.model.AvailabilityReason.OUT_OF_STOCK;
import static com.retail.store.availability_service.domain.model.AvailabilityReason.PRODUCT_DISABLED;
import static com.retail.store.availability_service.domain.model.AvailabilityStatus.AVAILABLE;
import static com.retail.store.availability_service.domain.model.AvailabilityStatus.LIMITED;
import static com.retail.store.availability_service.domain.model.AvailabilityStatus.UNAVAILABLE;
import static com.retail.store.availability_service.domain.model.AvailabilityStatus.UNKNOWN;
import static org.assertj.core.api.Assertions.assertThat;

import com.retail.store.availability_service.domain.model.AvailabilityReason;
import com.retail.store.availability_service.domain.model.AvailabilityStatus;
import com.retail.store.availability_service.domain.model.AvailabilityStockData;
import com.retail.store.availability_service.domain.model.ProductAvailability;
import org.junit.jupiter.api.Test;

class AvailabilityCalculatorTests {

	private final AvailabilityCalculator calculator = new AvailabilityCalculator();

	@Test
	void returnsUnknownWhenRequiredStockDataIsMissing() {
		assertAvailability(stockData(true, false, null, 5), UNKNOWN, INSUFFICIENT_DATA);
	}

	@Test
	void returnsUnknownWhenStockDataIsMissing() {
		assertAvailability(null, UNKNOWN, INSUFFICIENT_DATA);
	}

	@Test
	void returnsUnavailableWhenOnlineSalesAreDisabled() {
		assertAvailability(stockData(false, false, 10, 5), UNAVAILABLE, PRODUCT_DISABLED);
	}

	@Test
	void returnsUnavailableWhenProductIsBlocked() {
		assertAvailability(stockData(true, true, 10, 5), UNAVAILABLE, LOGISTIC_INCIDENT);
	}

	@Test
	void returnsUnavailableWhenNoStockIsAvailable() {
		assertAvailability(stockData(true, false, 0, 5), UNAVAILABLE, OUT_OF_STOCK);
	}

	@Test
	void returnsLimitedWhenStockEqualsThreshold() {
		assertAvailability(stockData(true, false, 5, 5), LIMITED, LOW_STOCK);
	}

	@Test
	void returnsAvailableWhenStockExceedsThreshold() {
		assertAvailability(stockData(true, false, 6, 5), AVAILABLE, null);
	}

	@Test
	void missingDataTakesPriorityOverAllOtherRules() {
		assertAvailability(stockData(false, true, null, 5), UNKNOWN, INSUFFICIENT_DATA);
	}

	@Test
	void disabledProductTakesPriorityOverBlockedAndStockRules() {
		assertAvailability(stockData(false, true, 0, 5), UNAVAILABLE, PRODUCT_DISABLED);
	}

	@Test
	void blockedProductTakesPriorityOverStockRules() {
		assertAvailability(stockData(true, true, 0, 5), UNAVAILABLE, LOGISTIC_INCIDENT);
	}

	@Test
	void outOfStockTakesPriorityOverLimitedStockRule() {
		assertAvailability(stockData(true, false, 0, 5), UNAVAILABLE, OUT_OF_STOCK);
	}

	private AvailabilityStockData stockData(
			Boolean onlineEnabled,
			Boolean blocked,
			Integer availableStock,
			Integer limitedStockThreshold
	) {
		return new AvailabilityStockData(onlineEnabled, blocked, availableStock, limitedStockThreshold);
	}

	private void assertAvailability(
			AvailabilityStockData stockData,
			AvailabilityStatus expectedStatus,
			AvailabilityReason expectedReason
	) {
		ProductAvailability availability = calculator.calculate(stockData);

		assertThat(availability.status()).isEqualTo(expectedStatus);
		assertThat(availability.reason()).isEqualTo(expectedReason);
	}
}
