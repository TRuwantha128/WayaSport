import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

@WebServlet("/OrderServlet")
public class OrderServlet extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("text/html;charset=UTF-8");

        // HTML form values
        int itemId = Integer.parseInt(request.getParameter("item"));
        int orderQty = Integer.parseInt(request.getParameter("quantity"));

        try {
            // Load MySQL JDBC Driver
            Class.forName("com.mysql.cj.jdbc.Driver");

            // DB Connection
            Connection con = DriverManager.getConnection(
                "jdbc:mysql://localhost:3306/wayasport",
                "root",
                "asdf4444"   // XAMPP default
            );

            // Check availability
            String checkSql =
                "SELECT ItemName, Quantity FROM itemissued WHERE ItemId=?";
            PreparedStatement ps = con.prepareStatement(checkSql);
            ps.setInt(1, itemId);

            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                String itemName = rs.getString("ItemName");
                int availableQty = rs.getInt("Quantity");
                if (orderQty <= 0) {
    response.getWriter().println(
        "<script>alert('❌ Invalid order quantity'); window.location='ItemSelect.html';</script>"
    );
    return;
}


                if (availableQty >= orderQty) {

                    // Update quantity
                    String updateSql =
                        "UPDATE itemissued SET Quantity = Quantity - ? WHERE ItemId=?";
                    PreparedStatement ps2 = con.prepareStatement(updateSql);
                    ps2.setInt(1, orderQty);
                    ps2.setInt(2, itemId);
                    ps2.executeUpdate();

                    response.getWriter().println(
                        "<script>alert('✅ Order successful for " + itemName +
                        "'); window.location='ItemSelect.html';</script>"
                    );

                } else {
                    response.getWriter().println(
                        "<script>alert('❌ Only " + availableQty +
                        " items available'); window.location='ItemSelect.html';</script>"
                    );
                }

            } else {
                response.getWriter().println(
                    "<script>alert('❌ Item not found'); window.location='ItemSelect.html';</script>"
                );
            }

            con.close();

        } catch (Exception e) {
            e.printStackTrace();
            response.getWriter().println(
                "<script>alert('DB ERROR: " + e.getMessage() + "');</script>"
            );
        }
    }
}
