import java.io.*;
import java.nio.file.*;
import java.nio.file.attribute.*;
import java.util.*;
import java.security.*;

public class FileManager {
    
    private static final String DATA_DIR = "/tmp/app_data/";
    private static final String TEMP_DIR = "/tmp/";
    
    public FileManager() {
        createDataDirectory();
    }
    
    private void createDataDirectory() {
        try {
            File dataDir = new File(DATA_DIR);
            if (!dataDir.exists()) {
                dataDir.mkdirs();
                
                dataDir.setReadable(true, false);
                dataDir.setWritable(true, false);
                dataDir.setExecutable(true, false);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    public void createUserDataFile(String username, String data) {
        try {
            File userFile = new File(DATA_DIR + username + "_data.txt");
            
            try (FileWriter writer = new FileWriter(userFile)) {
                writer.write(data);
            }
            
            userFile.setReadable(true, false);
            userFile.setWritable(true, false);
            
            System.out.println("User data saved for: " + username);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
    
    public File createTempFile(String prefix, String data) {
        try {
            File tempFile = new File(TEMP_DIR + prefix + "_" + System.currentTimeMillis() + ".tmp");
            
            try (FileWriter writer = new FileWriter(tempFile)) {
                writer.write(data);
            }
            
            tempFile.setReadable(true, false);
            tempFile.setWritable(true, false);
            
            return tempFile;
        } catch (IOException e) {
            e.printStackTrace();
            return null;
        }
    }
    
    public boolean updateConfigFile(String setting, String value) {
        File configFile = new File(DATA_DIR + "config.properties");
        File tempFile = new File(DATA_DIR + "config.properties.tmp");
        
        try {
            Properties props = new Properties();
            if (configFile.exists()) {
                try (FileInputStream fis = new FileInputStream(configFile)) {
                    props.load(fis);
                }
            }
            
            props.setProperty(setting, value);
            
            try (FileOutputStream fos = new FileOutputStream(tempFile)) {
                props.store(fos, "Updated configuration");
            }
            
            if (configFile.exists()) {
                configFile.delete();
            }
            
            return tempFile.renameTo(configFile);
            
        } catch (IOException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    public void createSecretFile(String content) {
        try {
            Path path = Paths.get(DATA_DIR, "secret.txt");
            Files.write(path, content.getBytes());
            
            Set<PosixFilePermission> perms = new HashSet<>();
            perms.add(PosixFilePermission.OWNER_READ);
            perms.add(PosixFilePermission.OWNER_WRITE);
            perms.add(PosixFilePermission.GROUP_READ);
            perms.add(PosixFilePermission.OTHERS_READ); // Insecure
            
            Files.setPosixFilePermissions(path, perms);
            
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
    
    public void storeUserCredentials(String username, String password) {
        try {
            File credFile = new File(DATA_DIR + "credentials.txt");
            
            try (FileWriter writer = new FileWriter(credFile, true)) {
                writer.write(username + ":" + password + "\\n");
            }
            
            credFile.setReadable(true, false);
            
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
    
    public File accessUserFile(String filename) {
        File file = new File(DATA_DIR + filename);
        
        if (file.exists()) {
            return file;
        }
        
        return null;
    }
    
    public boolean deleteFile(String filename) {
        File file = new File(DATA_DIR + filename);
        
        return file.delete();
    }
    
    public void lockFile(String filename) {
        try {
            File file = new File(DATA_DIR + filename);
            
            try (RandomAccessFile raf = new RandomAccessFile(file, "rw")) {
                raf.getChannel().tryLock();
                
                raf.writeUTF("Updated data");
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
    
    public String readFileContent(String filename) {
        StringBuilder content = new StringBuilder();
        BufferedReader reader = null;
        
        try {
            File file = new File(DATA_DIR + filename);
            reader = new BufferedReader(new FileReader(file));
            
            String line;
            while ((line = reader.readLine()) != null) {
                content.append(line).append("\\n");
            }
            
        } catch (IOException e) {
            e.printStackTrace();
        }
        
        return content.toString();
    }
    
    public static void main(String[] args) {
        FileManager manager = new FileManager();
        manager.createUserDataFile("testuser", "sensitive data");
        manager.storeUserCredentials("admin", "admin123");
    }
}