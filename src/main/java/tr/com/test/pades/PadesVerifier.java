package tr.com.test.pades;

import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfReader;
import com.itextpdf.signatures.PdfPKCS7;
import com.itextpdf.signatures.SignatureUtil;

import java.io.InputStream;
import java.util.List;

public class PadesVerifier {

    public static void main(String[] args) throws Exception {
        System.out.println("Signer Working Dir (user.dir): " + System.getProperty("user.dir"));


        InputStream signedPdfStream =
                new java.io.FileInputStream("/Users/bedirhan/Desktop/pades-demo/imzali_out.pdf");
        System.out.println(
                "Okunan dosya: /Users/bedirhan/Desktop/pades-demo/imzali_out.pdf"
        );




        if (signedPdfStream == null) {

            throw new IllegalStateException(
                    "resources içinde imzali.pdf bulunamadı. İstersen imzali.pdf'yi resources'a kopyala " +
                            "YA DA kodda FileInputStream(\"imzali.pdf\") satırını aç."
            );
        }

        PdfDocument pdfDoc = new PdfDocument(new PdfReader(signedPdfStream));
        SignatureUtil signUtil = new SignatureUtil(pdfDoc);

        List<String> names = signUtil.getSignatureNames();
        List<String> blank = signUtil.getBlankSignatureNames();
        System.out.println("Boş (imzalanmamış) imza alanı sayısı: " + blank.size());
        if (!blank.isEmpty()) {
            System.out.println("Boş alanlar: " + blank);
        }

        System.out.println("Bulunan imza sayısı: " + names.size());

        if (names.isEmpty()) {
            System.out.println("PDF içinde imza bulunamadı.");
            pdfDoc.close();
            return;
        }

        for (String name : names) {
            System.out.println("\n--- İmza: " + name + " ---");

            PdfPKCS7 pkcs7 = signUtil.readSignatureData(name);

            boolean integrityOk = pkcs7.verifySignatureIntegrityAndAuthenticity();

            System.out.println("Bütünlük (hash) doğrulaması: " + (integrityOk ? "OK" : "BOZUK"));

            System.out.println("İmzalayan: " + pkcs7.getSigningCertificate().getSubjectX500Principal());
            System.out.println("Hash algoritması: " + pkcs7.getHashAlgorithm());
            String keyAlg = pkcs7.getSigningCertificate().getPublicKey().getAlgorithm();
            String hashAlg = pkcs7.getHashAlgorithm();

            System.out.println("Anahtar algoritması (PublicKey): " + keyAlg);
            System.out.println("Hash algoritması: " + hashAlg);
            System.out.println("Tahmini birleşik imza algoritması: " + hashAlg + "with" + keyAlg);

        }

        pdfDoc.close();
    }
}
