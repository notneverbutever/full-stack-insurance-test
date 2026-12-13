package com.northgate.cover.quote;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

import com.northgate.cover.rating.BusinessType;
import com.northgate.cover.shared.time.Term;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/** A priced offer. Inserted once, never updated (A4). */
@Entity
@Table(name = "quote")
public class Quote {

	/** The creation day is day 1 of 30: valid through C+29 (D9). */
	static final int VALID_DAYS_AFTER_CREATION = 29;

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(name = "business_name", nullable = false, length = 200, updatable = false)
	private String businessName;

	@Enumerated(EnumType.STRING)
	@Column(name = "business_type", nullable = false, length = 20, updatable = false)
	private BusinessType businessType;

	@Column(name = "insured_value", nullable = false, precision = 12, scale = 2, updatable = false)
	private BigDecimal insuredValue;

	@Column(name = "start_date", nullable = false, updatable = false)
	private LocalDate startDate;

	@Column(name = "term_end", nullable = false, updatable = false)
	private LocalDate termEnd;

	@Column(name = "annual_premium", nullable = false, precision = 12, scale = 2, updatable = false)
	private BigDecimal annualPremium;

	@Column(name = "created_by", nullable = false, length = 200, updatable = false)
	private String createdBy;

	@Column(name = "created_on", nullable = false, updatable = false)
	private LocalDate createdOn;

	@Column(name = "last_valid_date", nullable = false, updatable = false)
	private LocalDate lastValidDate;

	@Column(name = "created_at", nullable = false, updatable = false)
	private Instant createdAt;

	protected Quote() {
	}

	static Quote create(String businessName, BusinessType businessType, BigDecimal insuredValue, LocalDate startDate,
			BigDecimal annualPremium, String createdBy, LocalDate today, Instant now) {
		Quote quote = new Quote();
		quote.businessName = businessName;
		quote.businessType = businessType;
		quote.insuredValue = insuredValue;
		quote.startDate = startDate;
		quote.termEnd = Term.startingOn(startDate).end();
		quote.annualPremium = annualPremium;
		quote.createdBy = createdBy;
		quote.createdOn = today;
		quote.lastValidDate = today.plusDays(VALID_DAYS_AFTER_CREATION);
		quote.createdAt = now;
		return quote;
	}

	/** Open or Expired on the given day (S1.4 AC1, D9). "Issued" arrives with Epic 2. */
	QuoteState stateOn(LocalDate today) {
		return today.isAfter(lastValidDate) ? QuoteState.EXPIRED : QuoteState.OPEN;
	}

	public Long getId() {
		return id;
	}

	public String getBusinessName() {
		return businessName;
	}

	public BusinessType getBusinessType() {
		return businessType;
	}

	public BigDecimal getInsuredValue() {
		return insuredValue;
	}

	public LocalDate getStartDate() {
		return startDate;
	}

	public LocalDate getTermEnd() {
		return termEnd;
	}

	public BigDecimal getAnnualPremium() {
		return annualPremium;
	}

	public String getCreatedBy() {
		return createdBy;
	}

	public LocalDate getCreatedOn() {
		return createdOn;
	}

	public LocalDate getLastValidDate() {
		return lastValidDate;
	}

	public Instant getCreatedAt() {
		return createdAt;
	}

}
