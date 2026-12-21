-- The service asks nobody for names (design 2026-12-21, section 4): the group's name comes with the message and is
-- stored with the entry, because groups cannot be renamed. The other three say what was tried and why it did not
-- happen (EXPENSE_REJECTED, PAYMENT_NOT_RECORDED, MEMBERSHIP_CHANGE_REFUSED). TEXT without a length or a list of
-- values: a long or new value from a sender must not send the message to the dead-letter queue.
ALTER TABLE notifications
    ADD COLUMN group_name    TEXT NOT NULL,
    ADD COLUMN expense_title TEXT,
    ADD COLUMN change        TEXT,
    ADD COLUMN reason        TEXT;
