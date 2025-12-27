package kfu.itis.chuprakov.servlets;

import com.fasterxml.jackson.databind.ObjectMapper;
import kfu.itis.chuprakov.binchecker.BinData;
import kfu.itis.chuprakov.service.*;

import javax.servlet.*;
import javax.servlet.http.*;
import javax.servlet.annotation.*;
import java.io.*;
import java.util.*;

@WebServlet(value = {"/index", "/check"}, loadOnStartup = 1)
public class MainServlet extends HttpServlet {
    private BinService binService;
    private HistoryService historyService;
    private StatsService statsService;
    private LoggingService loggingService;
    private ObjectMapper objectMapper;

    @Override
    public void init() throws ServletException {
        binService = new BinService();
        historyService = HistoryService.getInstance();
        statsService = StatsService.getInstance();
        loggingService = LoggingService.getInstance();
        objectMapper = new ObjectMapper();
        System.out.println("BIN Checker сервис запущен");
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        if (request.getRequestURI().equals(request.getContextPath() + "/") ||
                request.getRequestURI().equals(request.getContextPath())) {
            response.sendRedirect(request.getContextPath() + "/index");
            return;
        }

        request.setAttribute("history", historyService.getHistory());
        Map<String, Object> stats = statsService.getStats();
        request.setAttribute("stats", stats);

        loggingService.logStatistics(statsService.getStats().get("totalChecks") != null ?
                ((Number) statsService.getStats().get("totalChecks")).intValue() : 0, stats);

        RequestDispatcher dispatcher = request.getRequestDispatcher("/WEB-INF/views/index.ftl");
        dispatcher.forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.setContentType("application/json;charset=UTF-8");
        response.setCharacterEncoding("UTF-8");

        Map<String, Object> result = new HashMap<>();
        PrintWriter out = response.getWriter();

        String bin = request.getParameter("bin");
        if (bin != null) {
            bin = bin.replaceAll("\\s+", "");
        }

        if (bin == null || bin.isEmpty() || !bin.matches("\\d{6,8}")) {
            result.put("success", false);
            result.put("error", "Некорректный BIN номер. Должно быть 6-8 цифр.");
            loggingService.logCheck(bin != null ? bin : "N/A", false, null, null, "Invalid format");
        } else {
            try {
                BinData binData = binService.lookupBin(bin);
                historyService.addToHistory(binData);
                statsService.recordCheck(binData);

                result.put("success", true);
                result.put("data", binData.toMap());

                loggingService.logCheck(bin, true, binData.getBankName(), binData.getCountry(), null);

            } catch (Exception e) {
                result.put("success", false);
                result.put("error", e.getMessage());

                loggingService.logCheck(bin, false, null, null, e.getMessage());
            }
        }

        objectMapper.writeValue(out, result);
        out.flush();
    }
}