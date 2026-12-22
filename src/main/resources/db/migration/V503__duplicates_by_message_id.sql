-- Duplicates are refused by message id, so two facts with the same content (a person who joins, leaves and joins again
-- in one instant) are two entries. The modulith's V503 also made the table of processed messages; here the messaging
-- library brings it (V1).
ALTER TABLE notifications DROP CONSTRAINT uq_notifications_event;
