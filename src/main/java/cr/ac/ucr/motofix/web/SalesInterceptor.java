package cr.ac.ucr.motofix.web;

import cr.ac.ucr.motofix.model.SessionUser;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
public class SalesInterceptor implements HandlerInterceptor {
    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        Object value = request.getSession().getAttribute(SessionKeys.AUTH_USER);
        if (!(value instanceof SessionUser) || !((SessionUser) value).isSalesAllowed()) {
            response.sendRedirect(request.getContextPath() + "/access-denied");
            return false;
        }
        return true;
    }
}
