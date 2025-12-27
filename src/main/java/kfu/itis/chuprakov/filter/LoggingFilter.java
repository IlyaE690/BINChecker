package kfu.itis.chuprakov.filter;

import javax.servlet.*;
import javax.servlet.annotation.*;
import javax.servlet.http.*;
import java.io.IOException;

@WebFilter("/*")
public class LoggingFilter implements Filter {

    @Override
    public void init(FilterConfig filterConfig) throws ServletException {}

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest httpRequest = (HttpServletRequest) request;
        String uri = httpRequest.getRequestURI();

        if (uri.contains("/css/") || uri.contains("/js/") || uri.contains("/images/") ||
                uri.contains(".ico") || uri.contains("/favicon")) {
            chain.doFilter(request, response);
            return;
        }

        String method = httpRequest.getMethod();
        long startTime = System.currentTimeMillis();

        try {
            chain.doFilter(request, response);
        } finally {
            long duration = System.currentTimeMillis() - startTime;
            int status = ((HttpServletResponse) response).getStatus();

            String logMessage = String.format("[%s] %s %s - %dms - Status: %d",
                    new java.util.Date(), method, uri, duration, status);

            if (status >= 400) {
                System.err.println(logMessage);
            } else if (!uri.endsWith("/check") || method.equals("POST")) {
                System.out.println(logMessage);
            }
        }
    }

    @Override
    public void destroy() {}
}