create table loan_application (
    id uuid primary key,
    first_name varchar(255),
    last_name varchar(255),
    personal_code varchar(255),
    loan_period_months integer not null,
    interest_margin numeric(38, 2),
    base_interest_rate numeric(38, 2),
    loan_amount numeric(38, 2),
    status varchar(255) check (status in ('IN_REVIEW', 'REJECTED', 'APPROVED')),
    rejection_reason varchar(255) check (rejection_reason in ('CUSTOMER_TOO_OLD', 'MANUALLY_REJECTED'))
);

create table payment_schedule_installment (
    id uuid primary key,
    loan_application_id uuid not null,
    installment_number integer not null,
    due_date date,
    total_payment numeric(38, 2),
    principal_part numeric(38, 2),
    interest_part numeric(38, 2),
    remaining_balance numeric(38, 2),
    constraint fk_payment_schedule_loan_application
        foreign key (loan_application_id)
        references loan_application(id)
);