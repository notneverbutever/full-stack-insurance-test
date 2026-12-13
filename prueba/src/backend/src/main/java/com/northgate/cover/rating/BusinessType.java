package com.northgate.cover.rating;

import java.math.BigDecimal;

import com.northgate.cover.shared.Labeled;

/** The four business types and their rate per 1,000 of insured value (statement, rating rules). */
public enum BusinessType implements Labeled {

	OFFICE("Office", "1.20"),
	RETAIL_SHOP("Retail shop", "2.10"),
	RESTAURANT("Restaurant", "3.40"),
	WORKSHOP("Workshop", "4.50");

	private final String label;

	private final BigDecimal ratePerThousand;

	BusinessType(String label, String ratePerThousand) {
		this.label = label;
		this.ratePerThousand = new BigDecimal(ratePerThousand);
	}

	@Override
	public String label() {
		return label;
	}

	public BigDecimal ratePerThousand() {
		return ratePerThousand;
	}

}
