import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.util.*;

public class PortalServer {

    public static final int PORT = 8080;

    public static void main(String[] args) throws Exception {
        PortalServer s = new PortalServer();
        s.server.start();
        System.out.println("Server started http://localhost:" + PORT);
    }

    private PortalConnection conn;
    private HttpServer server;

    public PortalServer() throws Exception {
        this.server = HttpServer.create(new InetSocketAddress(PORT), 0);

        this.conn = new PortalConnection();

        server.createContext("/", (HttpExchange t) -> {
            String response =
               "<!doctype html>"+
               "<html lang=\"en\">"+
               "<head>"+
               "<link rel=\"stylesheet\" href=\"https://stackpath.bootstrapcdn.com/bootstrap/4.3.1/css/bootstrap.min.css\" integrity=\"sha384-ggOyR0iXCbMQv3Xipma34MD+dH/1fQ784/j6cY/iJTQUOhcWr7x9JvoRxT2MZw1T\" crossorigin=\"anonymous\">"+
               "</head><body class=\"bg-light\">"+
               "<div class=\"container\">"+
               "<form action=\"run\">"+
               "<div class=\"mb-3\">"+
               "<div class=\"input-group\">"+
               "  <input type=\"text\" name=\"student\" placeholder=\"Student ID\">"+
               "  <div class=\"input-group-append\">"+
               "    <input type=\"submit\" value=\"Run\">"+
               "  </div>"+
               "</div>"+
               "</div></form>"+
               "</div></body></html>";
            byte[] bytes = response.getBytes();
            t.sendResponseHeaders(200, bytes.length);
            OutputStream os = t.getResponseBody();
            os.write(bytes);
            os.close();
        });

        server.createContext("/run", (HttpExchange t) -> {
            String response =
                                """
                                <!DOCTYPE html>
                                <html lang="en">
                                <head>
                                    <meta charset="UTF-8">
                                    <meta name="viewport" content="width=device-width, initial-scale=1.0">
                                    <meta http-equiv="X-UA-Compatible" content="ie=edge">
                                    <title>Student Portal</title>
                                    <link rel="stylesheet" href="https://stackpath.bootstrapcdn.com/bootstrap/4.3.1/css/bootstrap.min.css" integrity="sha384-ggOyR0iXCbMQv3Xipma34MD+dH/1fQ784/j6cY/iJTQUOhcWr7x9JvoRxT2MZw1T" crossorigin="anonymous">
                                </head>
                                <body class="bg-light">
                                    <nav class="navbar navbar-dark bg-primary mb-4 shadow-sm">
                                        <div class="container">
                                            <span class="navbar-brand mb-0 h1">Student Course Portal</span>
                                            <button id="getData" class="btn btn-outline-light btn-sm">Refresh Info</button>
                                        </div>
                                    </nav>

                                    <div class="container pb-5">
                                        <!-- Course Registration Controls -->
                                        <div class="card shadow-sm mb-4">
                                            <div class="card-body">
                                                <h5 class="card-title">Course Management</h5>
                                                <div class="form-inline">
                                                    <input type="text" id="code" class="form-control mr-2 mb-2 mb-sm-0" placeholder="Course code (e.g. TDA357)">
                                                    <button id="register" class="btn btn-success mr-2">Register</button>
                                                    <button id="unregister" class="btn btn-danger">Unregister</button>
                                                </div>
                                                <div id="result" class="mt-3"></div>
                                            </div>
                                        </div>

                                        <!-- Student Information & Courses -->
                                        <div id="info">
                                            <div class="text-center text-muted py-5">Loading student data...</div>
                                        </div>
                                    </div>

                                    <script>
                                        const urlParams = new URLSearchParams(window.location.search);
                                        const studentId = urlParams.get('student');

                                        document.getElementById('getData').addEventListener('click', getData);
                                        document.getElementById('register').addEventListener('click', register);
                                        document.getElementById('unregister').addEventListener('click', unregister);

                                        getData();

                                        function showAlert(title, message, isSuccess) {
                                            const type = isSuccess ? 'alert-success' : 'alert-danger';
                                            document.getElementById('result').innerHTML = `
                                                <div class="alert ${type} mb-0" role="alert">
                                                    <strong>${title}:</strong> ${message}
                                                </div>`;
                                        }

                                        async function getData() {
                                            try {
                                                const res = await fetch(`info?student=${encodeURIComponent(studentId)}`);
                                                const data = await res.json();

                                                const finishedItems = (data.finished || []).map(course => `
                                                    <li class="list-group-item d-flex justify-content-between align-items-center">
                                                        <div>
                                                            <strong>${course.course}</strong> <span class="text-muted">(${course.code})</span>
                                                            <br><small class="text-muted">${course.credits} credits</small>
                                                        </div>
                                                        <span class="badge badge-primary badge-pill">Grade: ${course.grade}</span>
                                                    </li>
                                                `).join('') || '<li class="list-group-item text-muted">No completed courses yet.</li>';

                                                const registeredItems = (data.registered || []).map(course => `
                                                    <li class="list-group-item d-flex justify-content-between align-items-center">
                                                        <div>
                                                            <strong>${course.course}</strong> <span class="text-muted">(${course.code})</span>
                                                            <br>
                                                            <small class="text-info">
                                                                Status: ${course.status}${course.position ? ` (Queue position: ${course.position})` : ''}
                                                            </small>
                                                        </div>
                                                        <button class="btn btn-outline-danger btn-sm" onclick="unreg('${course.code}')">Unregister</button>
                                                    </li>
                                                `).join('') || '<li class="list-group-item text-muted">Not registered for any courses.</li>';

                                                const gradBadge = data.canGraduate
                                                    ? '<span class="badge badge-success">Yes</span>'
                                                    : '<span class="badge badge-secondary">No</span>';

                                                document.getElementById('info').innerHTML = `
                                                    <div class="row">
                                                        <!-- Profile Card -->
                                                        <div class="col-md-6 mb-4">
                                                            <div class="card shadow-sm h-100">
                                                                <div class="card-header bg-white font-weight-bold">Student Profile</div>
                                                                <div class="card-body">
                                                                    <p class="mb-2"><strong>Name:</strong> ${data.name}</p>
                                                                    <p class="mb-2"><strong>Student ID:</strong> ${data.student}</p>
                                                                    <p class="mb-2"><strong>Login:</strong> ${data.login}</p>
                                                                    <p class="mb-2"><strong>Program:</strong> ${data.program}</p>
                                                                    <p class="mb-0"><strong>Branch:</strong> ${data.branch || 'Not selected'}</p>
                                                                </div>
                                                            </div>
                                                        </div>

                                                        <!-- Academic Summary Card -->
                                                        <div class="col-md-6 mb-4">
                                                            <div class="card shadow-sm h-100">
                                                                <div class="card-header bg-white font-weight-bold">Academic Summary</div>
                                                                <div class="card-body">
                                                                    <p class="mb-2"><strong>Total Credits:</strong> ${data.totalCredits}</p>
                                                                    <p class="mb-2"><strong>Math Credits:</strong> ${data.mathCredits}</p>
                                                                    <p class="mb-2"><strong>Seminar Courses Passed:</strong> ${data.seminarCourses}</p>
                                                                    <p class="mb-0"><strong>Ready for Graduation:</strong> ${gradBadge}</p>
                                                                </div>
                                                            </div>
                                                        </div>
                                                    </div>

                                                    <div class="row">
                                                        <!-- Registered Courses -->
                                                        <div class="col-md-6 mb-4">
                                                            <div class="card shadow-sm">
                                                                <div class="card-header bg-white font-weight-bold">Registered Courses</div>
                                                                <ul class="list-group list-group-flush">${registeredItems}</ul>
                                                            </div>
                                                        </div>

                                                        <!-- Completed Courses -->
                                                        <div class="col-md-6 mb-4">
                                                            <div class="card shadow-sm">
                                                                <div class="card-header bg-white font-weight-bold">Completed Courses</div>
                                                                <ul class="list-group list-group-flush">${finishedItems}</ul>
                                                            </div>
                                                        </div>
                                                    </div>
                                                `;
                                            } catch (err) {
                                                alert(`There was an error fetching data: ${err}`);
                                            }
                                        }

                                        async function register() {
                                            const code = document.getElementById('code').value.trim();
                                            if (!code) return;

                                            try {
                                                const res = await fetch(`reg?student=${encodeURIComponent(studentId)}&course=${encodeURIComponent(code)}`);
                                                const data = await res.json();

                                                if (data.success) {
                                                    showAlert('Registration Successful', `Registered for ${code}.`, true);
                                                    document.getElementById('code').value = '';
                                                } else {
                                                    showAlert('Registration Failed', data.error, false);
                                                }
                                                getData();
                                            } catch (err) {
                                                alert(`There was an error: ${err}`);
                                            }
                                        }

                                        async function unreg(code) {
                                            try {
                                                const res = await fetch(`unreg?student=${encodeURIComponent(studentId)}&course=${encodeURIComponent(code)}`);
                                                const data = await res.json();

                                                if (data.success) {
                                                    showAlert('Unregistration Successful', `Removed from ${code}.`, true);
                                                } else {
                                                    showAlert('Unregistration Failed', data.error, false);
                                                }
                                                getData();
                                            } catch (err) {
                                                alert(`There was an error: ${err}`);
                                            }
                                        }

                                        function unregister() {
                                            const code = document.getElementById('code').value.trim();
                                            if (code) {
                                                unreg(code);
                                                document.getElementById('code').value = '';
                                            }
                                        }
                                    </script>
                                </body>
                                </html>
                                """;





            byte[] bytes = response.getBytes();
            //byte[] bytes = Files.readAllBytes(Paths.get("Test.html"));
            t.sendResponseHeaders(200, bytes.length);
            OutputStream os = t.getResponseBody();
            os.write(bytes);
            os.close();
        });

        server.createContext("/info", (HttpExchange t) -> {
            Map<String,String> input = queryToMap(t);
            try {
               byte[] bytes = conn.getInfo(input.get("student")).getBytes();
               t.sendResponseHeaders(200, bytes.length);
               OutputStream os = t.getResponseBody();
               os.write(bytes);
               os.close();
            } catch (Exception e) {
               e.printStackTrace();
               throw new RuntimeException(e);
            }
        });

        server.createContext("/reg", (HttpExchange t) -> {
            Map<String,String> input = queryToMap(t);
            String response = conn.register(input.get("student"),input.get("course"));
            byte[] bytes = response.getBytes();;
            t.sendResponseHeaders(200, bytes.length);
            OutputStream os = t.getResponseBody();
            os.write(bytes);
            os.close();
        });

        server.createContext("/unreg", (HttpExchange t) -> {
            Map<String,String> input = queryToMap(t);
            String response = conn.unregister(input.get("student"),input.get("course"));
            byte[] bytes = response.getBytes();;
            t.sendResponseHeaders(200, bytes.length);
            OutputStream os = t.getResponseBody();
            os.write(bytes);
            os.close();
        });

        server.setExecutor(null); // creates a default executor
    }

    public static Map<String, String> queryToMap(HttpExchange t){
       String query = t.getRequestURI().getRawQuery();
       Map<String, String> result = new HashMap<>();
       if(query==null)
         return result;
       for (String param : query.split("&")) {
           String[] entry = param.split("=", 2);
           if (entry.length > 1) {
               try {
                  result.put(URLDecoder.decode(entry[0], "UTF-8"),
                             URLDecoder.decode(entry[1], "UTF-8"));
               } catch (Exception e) {
               }
           }else{
               result.put(entry[0], "");
           }
       }
       return result;
    }
}