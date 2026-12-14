-- T1.5: whether a quote needs review is decided at creation and saved with the limit used (D21).
alter table quote
    add column needs_review boolean,
    add column review_limit numeric(12,2);

-- Quotes created before this migration were under the starting limit of 500,000.00 (D2)
update quote
   set review_limit = 500000.00,
       needs_review = insured_value > 500000.00;

alter table quote
    alter column needs_review set not null,
    alter column review_limit set not null,
    add constraint quote_review_limit_range check (review_limit between 10000.00 and 2000000.00),
    add constraint quote_needs_review_matches_limit check (needs_review = (insured_value > review_limit));
