package com.retail.store.availability_service.application.usecase;

import com.retail.store.availability_service.application.port.in.CheckProductAvailabilitiesCommand;
import com.retail.store.availability_service.application.port.in.CheckProductAvailabilitiesResult;
import com.retail.store.availability_service.application.port.in.ProductAvailabilityResult;
import com.retail.store.availability_service.application.port.out.ProductAvailabilityDataPort;
import com.retail.store.availability_service.domain.model.AvailabilityStockData;
import com.retail.store.availability_service.domain.model.ProductAvailability;
import com.retail.store.availability_service.domain.service.AvailabilityCalculator;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;

public class CheckProductAvailabilitiesUseCase {

	private final ProductAvailabilityDataPort productAvailabilityDataPort;
	private final AvailabilityCalculator availabilityCalculator;

	public CheckProductAvailabilitiesUseCase(
			ProductAvailabilityDataPort productAvailabilityDataPort,
			AvailabilityCalculator availabilityCalculator
	) {
		this.productAvailabilityDataPort = productAvailabilityDataPort;
		this.availabilityCalculator = availabilityCalculator;
	}

	public CheckProductAvailabilitiesResult execute(CheckProductAvailabilitiesCommand command) {
		String storeId = command.storeId();
		List<String> productIds = new ArrayList<>(new LinkedHashSet<>(command.productIds()));

		if (!productAvailabilityDataPort.storeExists(storeId)) {
			throw new StoreNotFoundException(storeId);
		}

		Map<String, AvailabilityStockData> stockDataByProductId =
				productAvailabilityDataPort.findByStoreIdAndProductIds(storeId, productIds);

		List<ProductAvailabilityResult> items = productIds.stream()
				.map(productId -> calculate(productId, stockDataByProductId.get(productId)))
				.toList();

		return new CheckProductAvailabilitiesResult(storeId, items);
	}

	private ProductAvailabilityResult calculate(String productId, AvailabilityStockData stockData) {
		ProductAvailability availability = availabilityCalculator.calculate(stockData);
		return new ProductAvailabilityResult(productId, availability.status(), availability.reason());
	}
}
