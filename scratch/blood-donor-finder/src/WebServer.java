import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Lightweight built-in HTTP server (uses standard JDK HttpServer - zero external dependencies).
 * Serves a live web UI on http://localhost:8080 powered by the exact same Java OOP classes.
 * Run with: java WebServer
 */
public class WebServer {
    private static final BloodBank bloodBank = new BloodBank();

    public static void main(String[] args) throws IOException {
        int port = 8080;
        HttpServer server = HttpServer.create(new InetSocketAddress(port), 0);

        server.createContext("/", WebServer::handleHome);
        server.createContext("/api/donors", WebServer::handleGetDonors);
        server.createContext("/api/register", WebServer::handleRegisterDonor);
        server.createContext("/api/status", WebServer::handleUpdateStatus);

        server.setExecutor(null);
        server.start();

        System.out.println("==================================================================");
        System.out.println("  Blood Donor Finder Web Server running at http://localhost:" + port);
        System.out.println("  Press Ctrl+C to stop.");
        System.out.println("==================================================================");
    }

    private static void handleHome(HttpExchange exchange) throws IOException {
        String html = buildHtmlPage();
        sendResponse(exchange, 200, "text/html; charset=UTF-8", html);
    }

    private static void handleGetDonors(HttpExchange exchange) throws IOException {
        Map<String, String> params = parseQuery(exchange.getRequestURI().getRawQuery());
        String bloodGroup = params.getOrDefault("bloodGroup", "").trim();
        String city = params.getOrDefault("city", "").trim();
        String mode = params.getOrDefault("mode", "compatible").trim();

        List<Donor> list;
        if (bloodGroup.isEmpty()) {
            list = bloodBank.getAllDonors();
        } else {
            SearchStrategy strategy = mode.equals("exact")
                    ? new ExactMatchSearch()
                    : new CompatiblePrioritySearch();
            list = city.isEmpty()
                    ? bloodBank.searchDonors(bloodGroup, strategy)
                    : bloodBank.searchDonors(bloodGroup, city, strategy);
        }

        StringBuilder json = new StringBuilder("[");
        for (int i = 0; i < list.size(); i++) {
            Donor d = list.get(i);
            if (i > 0) json.append(",");
            int priority = bloodGroup.isEmpty() ? 0 :
                    BloodCompatibilityChecker.getCompatibilityPriority(d.getBloodGroup(), bloodGroup);
            json.append(String.format(
                    "{\"id\":\"%s\",\"name\":\"%s\",\"age\":%d,\"bloodGroup\":\"%s\",\"city\":\"%s\",\"phone\":\"%s\",\"status\":\"%s\",\"priority\":%d}",
                    escape(d.getId()), escape(d.getName()), d.getAge(), escape(d.getBloodGroup()),
                    escape(d.getCity()), escape(d.getPhone()), escape(d.getStatus().name()), priority
            ));
        }
        json.append("]");
        sendResponse(exchange, 200, "application/json; charset=UTF-8", json.toString());
    }

    private static void handleRegisterDonor(HttpExchange exchange) throws IOException {
        if (!"POST".equalsIgnoreCase(exchange.getRequestMethod())) {
            sendResponse(exchange, 405, "application/json", "{\"error\":\"Method not allowed\"}");
            return;
        }
        String body = readBody(exchange.getRequestBody());
        Map<String, String> form = parseQuery(body);
        try {
            Donor d = bloodBank.addDonor(
                    form.getOrDefault("name", ""),
                    Integer.parseInt(form.getOrDefault("age", "0")),
                    form.getOrDefault("phone", ""),
                    form.getOrDefault("city", ""),
                    form.getOrDefault("bloodGroup", ""),
                    AvailabilityStatus.AVAILABLE,
                    "None"
            );
            sendResponse(exchange, 200, "application/json",
                    "{\"success\":true,\"id\":\"" + escape(d.getId()) + "\"}");
        } catch (IllegalArgumentException e) {
            sendResponse(exchange, 400, "application/json",
                    "{\"success\":false,\"error\":\"" + escape(e.getMessage()) + "\"}");
        }
    }

    private static void handleUpdateStatus(HttpExchange exchange) throws IOException {
        if (!"POST".equalsIgnoreCase(exchange.getRequestMethod())) {
            sendResponse(exchange, 405, "application/json", "{\"error\":\"Method not allowed\"}");
            return;
        }
        String body = readBody(exchange.getRequestBody());
        Map<String, String> form = parseQuery(body);
        try {
            String id = form.getOrDefault("id", "");
            AvailabilityStatus status = AvailabilityStatus.valueOf(form.getOrDefault("status", "AVAILABLE"));
            boolean updated = bloodBank.updateDonorStatus(id, status);
            if (updated) {
                sendResponse(exchange, 200, "application/json", "{\"success\":true}");
            } else {
                sendResponse(exchange, 404, "application/json", "{\"success\":false,\"error\":\"Donor not found\"}");
            }
        } catch (IllegalArgumentException e) {
            sendResponse(exchange, 400, "application/json", "{\"success\":false,\"error\":\"Invalid status\"}");
        }
    }

    private static void sendResponse(HttpExchange exchange, int status, String contentType, String body) throws IOException {
        byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", contentType);
        exchange.sendResponseHeaders(status, bytes.length);
        try (OutputStream os = exchange.getResponseBody()) {
            os.write(bytes);
        }
    }

    private static String readBody(InputStream is) throws IOException {
        return new String(is.readAllBytes(), StandardCharsets.UTF_8);
    }

    private static Map<String, String> parseQuery(String query) {
        Map<String, String> map = new HashMap<>();
        if (query == null || query.isEmpty()) return map;
        for (String pair : query.split("&")) {
            int idx = pair.indexOf('=');
            if (idx > 0) {
                String k = URLDecoder.decode(pair.substring(0, idx), StandardCharsets.UTF_8);
                String v = URLDecoder.decode(pair.substring(idx + 1), StandardCharsets.UTF_8);
                map.put(k, v);
            }
        }
        return map;
    }

    private static String escape(String s) {
        if (s == null) return "";
        return s.replace("\\", "\\\\").replace("\"", "\\\"");
    }

    private static String buildHtmlPage() {
        return """
        <!DOCTYPE html>
        <html lang="en">
        <head>
          <meta charset="UTF-8" />
          <meta name="viewport" content="width=device-width, initial-scale=1.0" />
          <title>Emergency Blood Donor Finder</title>
          <style>
            * { box-sizing: border-box; font-family: 'Segoe UI', sans-serif; }
            body { margin: 0; background: #f8fafc; color: #1e293b; }
            header { background: #b91c1c; color: white; padding: 20px 32px; }
            header h1 { margin: 0; font-size: 24px; }
            header p { margin: 4px 0 0; opacity: 0.9; font-size: 14px; }
            .container { max-width: 1100px; margin: 24px auto; padding: 0 16px; display: grid; grid-template-columns: 1fr 2fr; gap: 20px; }
            .card { background: white; border-radius: 10px; padding: 20px; box-shadow: 0 2px 8px rgba(0,0,0,0.06); }
            h2 { margin-top: 0; font-size: 18px; color: #991b1b; }
            label { display: block; font-size: 13px; font-weight: 600; margin-top: 10px; }
            input, select { width: 100%; padding: 8px 10px; margin-top: 4px; border: 1px solid #cbd5e1; border-radius: 6px; }
            button { margin-top: 14px; padding: 10px 16px; border: none; border-radius: 6px; background: #dc2626; color: white; font-weight: 600; cursor: pointer; }
            button:hover { background: #b91c1c; }
            button.secondary { background: #475569; }
            .search-bar { display: flex; gap: 10px; flex-wrap: wrap; align-items: end; margin-bottom: 16px; }
            .search-bar > div { flex: 1; min-width: 120px; }
            table { width: 100%; border-collapse: collapse; font-size: 14px; }
            th, td { padding: 10px 8px; border-bottom: 1px solid #e2e8f0; text-align: left; }
            th { background: #fef2f2; color: #991b1b; }
            .badge { padding: 3px 8px; border-radius: 12px; font-size: 12px; font-weight: 600; }
            .AVAILABLE { background: #dcfce7; color: #166534; }
            .RECENTLY_DONATED { background: #fef9c3; color: #854d0e; }
            .UNAVAILABLE { background: #fee2e2; color: #991b1b; }
            .msg { margin-top: 10px; font-size: 13px; font-weight: 600; }
            @media (max-width: 800px) { .container { grid-template-columns: 1fr; } }
          </style>
        </head>
        <body>
          <header>
            <h1>Emergency Blood Donor Finder &amp; Management System</h1>
            <p>Java OOP Project (Person &rarr; Donor/Recipient, BloodCompatibilityChecker, SearchStrategy Polymorphism)</p>
          </header>
          <div class="container">
            <div class="card">
              <h2>Register New Donor</h2>
              <form id="registerForm">
                <label>Full Name</label><input name="name" required placeholder="e.g. Rahul Kumar" />
                <label>Age (18-65)</label><input name="age" type="number" min="18" max="65" required />
                <label>Phone (10 digits)</label><input name="phone" required placeholder="9876543210" />
                <label>City</label><input name="city" required placeholder="Bengaluru" />
                <label>Blood Group</label>
                <select name="bloodGroup">
                  <option>O-</option><option>O+</option><option>A+</option><option>A-</option>
                  <option>B+</option><option>B-</option><option>AB+</option><option>AB-</option>
                </select>
                <button type="submit">Register Donor</button>
                <div id="regMsg" class="msg"></div>
              </form>
            </div>
            <div class="card">
              <h2>Search Compatible Donors</h2>
              <div class="search-bar">
                <div>
                  <label>Required Blood Group</label>
                  <select id="sGroup">
                    <option value="">All Donors</option>
                    <option>O-</option><option>O+</option><option>A+</option><option>A-</option>
                    <option>B+</option><option>B-</option><option>AB+</option><option>AB-</option>
                  </select>
                </div>
                <div>
                  <label>City (Optional)</label>
                  <input id="sCity" placeholder="e.g. Bengaluru" />
                </div>
                <div>
                  <label>Search Strategy</label>
                  <select id="sMode">
                    <option value="compatible">Compatible Priority</option>
                    <option value="exact">Exact Match Only</option>
                  </select>
                </div>
                <button onclick="loadDonors()">Search</button>
              </div>
              <table>
                <thead>
                  <tr><th>ID</th><th>Name</th><th>Group</th><th>City</th><th>Phone</th><th>Status</th><th>Update</th></tr>
                </thead>
                <tbody id="donorBody"></tbody>
              </table>
            </div>
          </div>
          <script>
            async function loadDonors() {
              const g = document.getElementById('sGroup').value;
              const c = document.getElementById('sCity').value;
              const m = document.getElementById('sMode').value;
              const res = await fetch('/api/donors?bloodGroup=' + encodeURIComponent(g) + '&city=' + encodeURIComponent(c) + '&mode=' + encodeURIComponent(m));
              const data = await res.json();
              const tbody = document.getElementById('donorBody');
              tbody.innerHTML = data.length === 0 ? '<tr><td colspan="7">No matching available donors found.</td></tr>' : data.map(d => `
                <tr>
                  <td>${d.id}</td>
                  <td>${d.name} ${d.priority === 1 ? '<strong>(Exact)</strong>' : d.priority === 2 ? '(Compatible)' : ''}</td>
                  <td><strong>${d.bloodGroup}</strong></td>
                  <td>${d.city}</td>
                  <td>${d.phone}</td>
                  <td><span class="badge ${d.status}">${d.status.replace('_', ' ')}</span></td>
                  <td>
                    <select onchange="updateStatus('${d.id}', this.value)">
                      <option value="AVAILABLE" ${d.status==='AVAILABLE'?'selected':''}>Available</option>
                      <option value="RECENTLY_DONATED" ${d.status==='RECENTLY_DONATED'?'selected':''}>Recently Donated</option>
                      <option value="UNAVAILABLE" ${d.status==='UNAVAILABLE'?'selected':''}>Unavailable</option>
                    </select>
                  </td>
                </tr>
              `).join('');
            }
            async function updateStatus(id, status) {
              await fetch('/api/status', {
                method: 'POST',
                headers: {'Content-Type': 'application/x-www-form-urlencoded'},
                body: 'id=' + encodeURIComponent(id) + '&status=' + encodeURIComponent(status)
              });
              loadDonors();
            }
            document.getElementById('registerForm').addEventListener('submit', async (e) => {
              e.preventDefault();
              const form = new URLSearchParams(new FormData(e.target)).toString();
              const res = await fetch('/api/register', {
                method: 'POST',
                headers: {'Content-Type': 'application/x-www-form-urlencoded'},
                body: form
              });
              const data = await res.json();
              const msg = document.getElementById('regMsg');
              if (data.success) {
                msg.style.color = '#166534';
                msg.textContent = 'Registered! Donor ID: ' + data.id;
                e.target.reset();
                loadDonors();
              } else {
                msg.style.color = '#991b1b';
                msg.textContent = 'Error: ' + data.error;
              }
            });
            loadDonors();
          </script>
        </body>
        </html>
        """;
    }
}
