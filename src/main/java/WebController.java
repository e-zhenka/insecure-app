import java.io.*;
import javax.servlet.*;
import javax.servlet.http.*;
import javax.servlet.annotation.WebServlet;

@WebServlet("/user")
public class WebController extends HttpServlet {
    
    private static final long serialVersionUID = 1L;
    
    public WebController() {
        super();
    }
    
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String username = request.getParameter("username");
        String message = request.getParameter("message");
        String theme = request.getParameter("theme");
        
        response.setContentType("text/html");
        PrintWriter out = response.getWriter();
        
        out.println("<!DOCTYPE html>");
        out.println("<html>");
        out.println("<head>");
        out.println("<title>User Profile</title>");
        
        out.println("<style>");
        out.println("body { background-color: " + theme + "; }");
        out.println("</style>");
        
        out.println("</head>");
        out.println("<body>");
        
        out.println("<h1>Welcome, " + username + "!</h1>");
        
        out.println("<div id='" + username + "'></div>");
        
        out.println("<script>");
        out.println("var userMessage = '" + message + "';");
        out.println("document.getElementById('" + username + "').innerHTML = userMessage;");
        out.println("</script>");
        
        out.println("<button onclick=\"alert('" + message + "')\">Click me</button>");
        
        out.println("</body>");
        out.println("</html>");
    }
    
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String username = request.getParameter("username");
        String comment = request.getParameter("comment");
        
        saveComment(username, comment);
        
        response.sendRedirect("user?username=" + username + "&message=" + comment);
    }
    
    private void saveComment(String username, String comment) {
        System.out.println("Saving comment for " + username + ": " + comment);
    }
    
    protected void doPut(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String userData = readRequestBody(request);
        
        response.setContentType("application/json");
        PrintWriter out = response.getWriter();
        
        out.println("{\"status\": \"success\", \"data\": " + userData + "}");
    }
    
    private String readRequestBody(HttpServletRequest request) throws IOException {
        StringBuilder buffer = new StringBuilder();
        BufferedReader reader = request.getReader();
        String line;
        while ((line = reader.readLine()) != null) {
            buffer.append(line);
        }
        return buffer.toString();
    }
}