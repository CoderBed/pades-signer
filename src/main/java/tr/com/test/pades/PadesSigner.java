package tr.com.test.pades;

import com.itextpdf.kernel.pdf.PdfReader;
import com.itextpdf.kernel.pdf.StampingProperties;
import com.itextpdf.signatures.BouncyCastleDigest;
import com.itextpdf.signatures.IExternalDigest;
import com.itextpdf.signatures.IExternalSignature;
import com.itextpdf.signatures.PdfSigner;
import com.itextpdf.signatures.PrivateKeySignature;


import org.bouncycastle.jce.provider.BouncyCastleProvider;

import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.security.KeyStore;
import java.security.PrivateKey;
import java.security.Security;
import java.security.cert.Certificate;

public class PadesSigner {

    public static void main(String[] args) throws Exception {
        System.out.println("Signer Working Dir (user.dir): " + System.getProperty("user.dir"));

        String inputPath = "src/main/resources/ornek.pdf";
        String outputPath = "imzali_out.pdf";


        System.out.println("Signer user.dir = " + System.getProperty("user.dir"));
        System.out.println("Input absolute path = " + new java.io.File(inputPath).getAbsolutePath());
        System.out.println("Input exists? " + new java.io.File(inputPath).exists());
        System.out.println("Output absolute path = " + new java.io.File(outputPath).getAbsolutePath());


        Security.addProvider(new BouncyCastleProvider());

        InputStream pdfStream = PadesSigner.class.getClassLoader().getResourceAsStream("ornek.pdf");
        if (pdfStream == null) {
            throw new FileNotFoundException("resources içinde ornek.pdf bulunamadı (src/main/resources/ornek.pdf).");
        }

        InputStream p12Stream = PadesSigner.class.getClassLoader().getResourceAsStream("test.p12");
        if (p12Stream == null) {
            throw new FileNotFoundException("resources içinde test.p12 bulunamadı (src/main/resources/test.p12).");
        }

        char[] password = "123456".toCharArray();
        KeyStore ks = KeyStore.getInstance("PKCS12");
        ks.load(p12Stream, password);

        String alias = "testimza";
        if (!ks.containsAlias(alias)) {
            alias = ks.aliases().nextElement();
        }

        PrivateKey privateKey = (PrivateKey) ks.getKey(alias, password);
        Certificate[] chain = ks.getCertificateChain(alias);

        PdfSigner signer = new PdfSigner(
                new PdfReader(inputPath),
                new FileOutputStream(outputPath),
                new StampingProperties().useAppendMode()
        );



        IExternalSignature signature = new PrivateKeySignature(
                privateKey,
                "SHA256",
                BouncyCastleProvider.PROVIDER_NAME
        );

        IExternalDigest digest = new BouncyCastleDigest();

        signer.signDetached(
                digest,
                signature,
                chain,
                null,
                null,
                null,
                0,
                PdfSigner.CryptoStandard.CADES
        );

        System.out.println("Signer Working Dir (user.dir): " + System.getProperty("user.dir"));
        System.out.println("inputPath = " + inputPath);
        System.out.println("outputPath = " + outputPath);


        System.out.println("PDF imzalandı: imzali_out.pdf");
    }
}
