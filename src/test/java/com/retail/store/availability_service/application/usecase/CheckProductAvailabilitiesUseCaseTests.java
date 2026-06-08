package com.retail.store.availability_service.application.usecase;

import static com.retail.store.availability_service.domain.model.AvailabilityReason.INSUFFICIENT_DATA;
import static com.retail.store.availability_service.domain.model.AvailabilityReason.LOW_STOCK;
import static com.retail.store.availability_service.domain.model.AvailabilityReason.OUT_OF_STOCK;
import static com.retail.store.availability_service.domain.model.AvailabilityStatus.AVAILABLE;
import static com.retail.store.availability_service.domain.model.AvailabilityStatus.LIMITED;
import static com.retail.store.availability_service.domain.model.AvailabilityStatus.UNAVAILABLE;
import static com.retail.store.availability_service.domain.model.AvailabilityStatus.UNKNOWN;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.retail.store.availability_service.application.port.in.CheckProductAvailabilitiesCommand;
import com.retail.store.availability_service.application.port.in.CheckProductAvailabilitiesResult;
import com.retail.store.availability_service.application.port.in.ProductAvailabilityResult;
import com.retail.store.availability_service.application.port.out.ProductAvailabilityDataPort;
import com.retail.store.availability_service.domain.model.AvailabilityStockData;
import com.retail.store.availability_service.domain.service.AvailabilityCalculator;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class CheckProductAvailabilitiesUseCaseTests {

	@Mock
	private ProductAvailabilityDataPort productAvailabilityDataPort;

	@Test
	void returnsCalculatedAvailabilityInFirstOccurrenceOrder() {
		when(productAvailabilityDataPort.storeExists("MAD001")).thenReturn(true);
		when(productAvailabilityDataPort.findByStoreIdAndProductIds(
				"MAD001",
				List.of("PROD-2", "PROD-1", "PROD-3")
		)).thenReturn(Map.of(
				"PROD-1", stockData(true, false, 10, 5),
				"PROD-2", stockData(true, false, 2, 5),
				"PROD-3", stockData(true, false, 0, 5)
		));

		CheckProductAvailabilitiesResult result = useCase().execute(command(
				"MAD001",
				"PROD-2", "PROD-1", "PROD-2", "PROD-3", "PROD-1"
		));

		assertThat(result.storeId()).isEqualTo("MAD001");
		assertThat(result.items()).containsExactly(
				new ProductAvailabilityResult("PROD-2", LIMITED, LOW_STOCK),
				new ProductAvailabilityResult("PROD-1", AVAILABLE, null),
				new ProductAvailabilityResult("PROD-3", UNAVAILABLE, OUT_OF_STOCK)
		);
		verify(productAvailabilityDataPort).findByStoreIdAndProductIds(
				"MAD001",
				List.of("PROD-2", "PROD-1", "PROD-3")
		);
	}

	@Test
	void returnsUnknownWhenBatchResultHasNoDataForProduct() {
		when(productAvailabilityDataPort.storeExists("MAD001")).thenReturn(true);
		when(productAvailabilityDataPort.findByStoreIdAndProductIds(
				"MAD001",
				List.of("PROD-MISSING")
		)).thenReturn(Map.of());

		CheckProductAvailabilitiesResult result = useCase().execute(command("MAD001", "PROD-MISSING"));

		assertThat(result.items()).containsExactly(
				new ProductAvailabilityResult("PROD-MISSING", UNKNOWN, INSUFFICIENT_DATA)
		);
	}

	@Test
	void rejectsMissingStoreWithoutFetchingProductData() {
		when(productAvailabilityDataPort.storeExists("UNKNOWN")).thenReturn(false);

		assertThatThrownBy(() -> useCase().execute(command("UNKNOWN", "PROD-1")))
				.isInstanceOf(StoreNotFoundException.class)
				.hasMessage("Store not found: UNKNOWN");

		verify(productAvailabilityDataPort, never())
				.findByStoreIdAndProductIds("UNKNOWN", List.of("PROD-1"));
	}

	private CheckProductAvailabilitiesUseCase useCase() {
		return new CheckProductAvailabilitiesUseCase(
				productAvailabilityDataPort,
				new AvailabilityCalculator()
		);
	}

	private CheckProductAvailabilitiesCommand command(String storeId, String... productIds) {
		return new CheckProductAvailabilitiesCommand(storeId, List.of(productIds));
	}

	private AvailabilityStockData stockData(
			Boolean onlineEnabled,
			Boolean blocked,
			Integer availableStock,
			Integer limitedStockThreshold
	) {
		return new AvailabilityStockData(onlineEnabled, blocked, availableStock, limitedStockThreshold);
	}
}
