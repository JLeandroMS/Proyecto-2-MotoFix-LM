package cr.ac.ucr.motofix.model;

public class BillingResult {
    private final Long sourceId;
    private final Long documentId;

    public BillingResult(Long sourceId, Long documentId) {
        this.sourceId = sourceId;
        this.documentId = documentId;
    }

    public Long getSourceId() { return sourceId; }
    public Long getDocumentId() { return documentId; }
}
