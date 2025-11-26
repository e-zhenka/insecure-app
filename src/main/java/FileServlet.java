import java.io.*;
import javax.servlet.*;
import javax.servlet.http.*;
import javax.servlet.annotation.WebServlet;
import java.nio.file.*;
import java.util.zip.*;

@WebServlet("/files")
public class FileServlet extends HttpServlet {
    
    private static final long serialVersionUID = 1L;
    
    private static final String BASE_DIR = "/tmp/userfiles/";
    
    private static final String EXTRACT_DIR = "/tmp/extracted/";
    
    public FileServlet() {
        super();
    }
    
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String fileName = request.getParameter("file");
        
        try {
            File file = new File(BASE_DIR + fileName);
            
            if (file.exists() && file.isFile()) {
                String contentType = getServletContext().getMimeType(file.getName());
                if (contentType == null) {
                    contentType = "application/octet-stream";
                }
                
                response.setContentType(contentType);
                response.setHeader("Content-Disposition", "attachment; filename=\"" + file.getName() + "\"");
                
                try (FileInputStream in = new FileInputStream(file);
                     OutputStream out = response.getOutputStream()) {
                    byte[] buffer = new byte[4096];
                    int bytesRead;
                    while ((bytesRead = in.read(buffer)) != -1) {
                        out.write(buffer, 0, bytesRead);
                    }
                }
            } else {
                response.sendError(HttpServletResponse.SC_NOT_FOUND, "File not found");
            }
        } catch (Exception e) {
            response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Error accessing file");
            e.printStackTrace();
        }
    }
    
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String action = request.getParameter("action");
        String path = request.getParameter("path");
        
        if ("read".equals(action)) {
            readFile(response, path);
        } else if ("write".equals(action)) {
            String content = request.getParameter("content");
            writeFile(response, path, content);
        } else if ("delete".equals(action)) {
            deleteFile(response, path);
        } else if ("extract".equals(action)) {
            extractZipFile(response, path);
        } else {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Invalid action");
        }
    }
    
    private void readFile(HttpServletResponse response, String filePath) throws IOException {
        try {
            File file = new File(BASE_DIR, filePath);
            
            if (file.exists() && file.isFile()) {
                response.setContentType("text/plain");
                
                try (BufferedReader reader = new BufferedReader(new FileReader(file));
                     PrintWriter writer = response.getWriter()) {
                    
                    String line;
                    while ((line = reader.readLine()) != null) {
                        writer.println(line);
                    }
                }
            } else {
                response.sendError(HttpServletResponse.SC_NOT_FOUND, "File not found");
            }
        } catch (Exception e) {
            response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Error reading file");
            e.printStackTrace();
        }
    }
    
    private void writeFile(HttpServletResponse response, String filePath, String content) throws IOException {
        try {
            File file = new File(BASE_DIR + filePath);
            
            file.getParentFile().mkdirs();
            
            try (FileWriter writer = new FileWriter(file)) {
                writer.write(content);
            }
            
            response.setContentType("text/plain");
            response.getWriter().println("File written successfully");
        } catch (Exception e) {
            response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Error writing file");
            e.printStackTrace();
        }
    }
    
    private void deleteFile(HttpServletResponse response, String filePath) throws IOException {
        try {
            File file = new File(BASE_DIR + "/" + filePath);
            
            if (file.exists()) {
                if (file.delete()) {
                    response.setContentType("text/plain");
                    response.getWriter().println("File deleted successfully");
                } else {
                    response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Failed to delete file");
                }
            } else {
                response.sendError(HttpServletResponse.SC_NOT_FOUND, "File not found");
            }
        } catch (Exception e) {
            response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Error deleting file");
            e.printStackTrace();
        }
    }
    
    private void extractZipFile(HttpServletResponse response, String zipFilePath) throws IOException {
        try {
            File zipFile = new File(BASE_DIR, zipFilePath);
            
            if (!zipFile.exists()) {
                response.sendError(HttpServletResponse.SC_NOT_FOUND, "Zip file not found");
                return;
            }
            
            File extractDir = new File(EXTRACT_DIR);
            if (!extractDir.exists()) {
                extractDir.mkdirs();
            }
            
            try (ZipInputStream zipIn = new ZipInputStream(new FileInputStream(zipFile))) {
                ZipEntry entry;
                while ((entry = zipIn.getNextEntry()) != null) {
                    String entryName = entry.getName();
                    
                    File outputFile = new File(EXTRACT_DIR, entryName);
                    
                    if (entry.isDirectory()) {
                        outputFile.mkdirs();
                    } else {
                        outputFile.getParentFile().mkdirs();
                        
                        try (FileOutputStream out = new FileOutputStream(outputFile)) {
                            byte[] buffer = new byte[4096];
                            int bytesRead;
                            while ((bytesRead = zipIn.read(buffer)) != -1) {
                                out.write(buffer, 0, bytesRead);
                            }
                        }
                    }
                    zipIn.closeEntry();
                }
            }
            
            response.setContentType("text/plain");
            response.getWriter().println("Zip file extracted successfully");
        } catch (Exception e) {
            response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Error extracting zip file");
            e.printStackTrace();
        }
    }
}