package smartserve;

public class QRCodeAccess {
    private String websiteLink;

    public QRCodeAccess(String websiteLink) {
        this.websiteLink = websiteLink;
    }

    public String getWebsiteLink() { return websiteLink; }

    public String generateQR() {
        return "QR[" + websiteLink + "]";
    }
}
