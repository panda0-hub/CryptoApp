import java.io.FileOutputStream;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.security.*;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.X509EncodedKeySpec;
import javax.crypto.Cipher;
import java.util.Base64;
import java.util.Scanner;

public class CryptoApp {

    public static void main(String[] args) throws Exception {
        Scanner scanner = new Scanner(System.in);

        while (true) {
            System.out.println("\n=== RSA ENCRYPTION TOOL ===");
            System.out.println("1. Generate & Save New Keys");
            System.out.println("2. Encrypt a Message (Requires public.key)");
            System.out.println("3. Decrypt a Message (Requires private.key)");
            System.out.println("4. Exit");
            System.out.print("Choose an option: ");

            String choice = scanner.nextLine();

            try {
                if (choice.equals("1")) {
                    generateAndSaveKeys();
                } else if (choice.equals("2")) {
                    encryptMessage(scanner);
                } else if (choice.equals("3")) {
                    decryptMessage(scanner);
                } else if (choice.equals("4")) {
                    System.out.println("Goodbye!");
                    break;
                } else {
                    System.out.println("Invalid choice.");
                }
            } catch (Exception e) {
                System.out.println("An error occurred: " + e.getMessage());
                System.out.println("Make sure your key files are in the same folder as this program!");
            }
        }
        scanner.close();
    }

    // --- 1. GENERATE AND SAVE KEYS ---
    public static void generateAndSaveKeys() throws Exception {
        KeyPairGenerator generator = KeyPairGenerator.getInstance("RSA");
        generator.initialize(2048);
        KeyPair pair = generator.generateKeyPair();

        // Save Public Key to a file
        try (FileOutputStream fos = new FileOutputStream("public.key")) {
            fos.write(pair.getPublic().getEncoded());
        }

        // Save Private Key to a file
        try (FileOutputStream fos = new FileOutputStream("private.key")) {
            fos.write(pair.getPrivate().getEncoded());
        }

        System.out.println("\nSUCCESS! 'public.key' and 'private.key' have been saved to your folder.");
        System.out.println("Send 'public.key' to your friend. KEEP 'private.key' SECRET!");
    }

    // --- 2. ENCRYPT WITH PUBLIC KEY ---
    public static void encryptMessage(Scanner scanner) throws Exception {
        System.out.print("\nEnter the secret message: ");
        String message = scanner.nextLine();

        // Read the public key file from the hard drive
        byte[] keyBytes = Files.readAllBytes(Paths.get("public.key"));
        X509EncodedKeySpec spec = new X509EncodedKeySpec(keyBytes);
        KeyFactory keyFactory = KeyFactory.getInstance("RSA");
        PublicKey publicKey = keyFactory.generatePublic(spec);

        // Encrypt
        Cipher cipher = Cipher.getInstance("RSA");
        cipher.init(Cipher.ENCRYPT_MODE, publicKey);
        byte[] encryptedBytes = cipher.doFinal(message.getBytes());

        System.out.println("\nHere is your locked message. Send this to your friend:");
        System.out.println(Base64.getEncoder().encodeToString(encryptedBytes));
    }

    // --- 3. DECRYPT WITH PRIVATE KEY ---
    public static void decryptMessage(Scanner scanner) throws Exception {
        System.out.print("\nEnter the locked message (Base64 text): ");
        String encryptedText = scanner.nextLine();

        // Read the private key file from the hard drive
        byte[] keyBytes = Files.readAllBytes(Paths.get("private.key"));
        PKCS8EncodedKeySpec spec = new PKCS8EncodedKeySpec(keyBytes);
        KeyFactory keyFactory = KeyFactory.getInstance("RSA");
        PrivateKey privateKey = keyFactory.generatePrivate(spec);

        // Decrypt
        Cipher cipher = Cipher.getInstance("RSA");
        cipher.init(Cipher.DECRYPT_MODE, privateKey);
        byte[] decodedBytes = Base64.getDecoder().decode(encryptedText);
        byte[] decryptedBytes = cipher.doFinal(decodedBytes);

        System.out.println("\nUNLOCKED MESSAGE:");
        System.out.println(new String(decryptedBytes));
    }
}