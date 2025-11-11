package com.eventcalendar;

import java.io.IOException;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.PrintWriter;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.HashMap;

public class CalendarServlet extends HttpServlet {
    private HashMap<String, String> events = new HashMap<>();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String monthStr = request.getParameter("month");
        String yearStr = request.getParameter("year");

        LocalDate today = LocalDate.now();
        int month = (monthStr != null) ? Integer.parseInt(monthStr) : today.getMonthValue();
        int year = (yearStr != null) ? Integer.parseInt(yearStr) : today.getYear();

        YearMonth ym = YearMonth.of(year, month);

        response.setContentType("text/html");
        PrintWriter out = response.getWriter();

        out.println("<html><head><title>Event Calendar</title>");
        out.println("<link rel='stylesheet' href='css/style.css'>");
        out.println("</head><body>");
        out.println("<h1>Event Calendar - " + month + "/" + year + "</h1>");

        out.println("<form method='get'>Month: <input type='number' name='month' value='" + month + "' min='1' max='12'>");
        out.println("Year: <input type='number' name='year' value='" + year + "'>");
        out.println("<input type='submit' value='Go'></form>");

        out.println("<table border='1'><tr>");
        String[] days = {"Sun","Mon","Tue","Wed","Thu","Fri","Sat"};
        for (String d : days) out.println("<th>" + d + "</th>");
        out.println("</tr><tr>");

        int firstDay = ym.atDay(1).getDayOfWeek().getValue() % 7;
        for (int i = 0; i < firstDay; i++) out.println("<td></td>");

        for (int day = 1; day <= ym.lengthOfMonth(); day++) {
            String key = day + "-" + month + "-" + year;
            out.print("<td>");
            out.print("<form method='post' style='margin:0;'>");
            out.print(day + "<br>");
            if (events.containsKey(key)) out.print("<small>* " + events.get(key) + "</small>");
            out.print("<input type='hidden' name='day' value='" + day + "'>");
            out.print("<input type='hidden' name='month' value='" + month + "'>");
            out.print("<input type='hidden' name='year' value='" + year + "'>");
            out.print("<input type='text' name='event' placeholder='Event'>");
            out.print("<input type='submit' value='Add'>");
            out.print("</form>");
            out.print("</td>");
            if ((day + firstDay) % 7 == 0) out.println("</tr><tr>");
        }

        out.println("</tr></table></body></html>");
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String day = request.getParameter("day");
        String month = request.getParameter("month");
        String year = request.getParameter("year");
        String event = request.getParameter("event");

        if (event != null && !event.isEmpty()) {
            String key = day + "-" + month + "-" + year;
            events.put(key, event);
        }
        doGet(request, response);
    }
}
