package com.shashi.srv;

import java.io.IOException;
import java.net.URLEncoder;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

/**
 * Servlet implementation class LogoutSrv
 */
@WebServlet("/LogoutSrv")
public class LogoutSrv extends HttpServlet {
	private static final long serialVersionUID = 1L;

	public LogoutSrv() {
		super();
	}

	@Override
	protected void doGet(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {

		// Ne pas créer de session si elle n'existe pas
		HttpSession session = request.getSession(false);
		if (session != null) {
			session.invalidate(); // détruit toutes les informations de session
		}

		// Rediriger vers la page de login avec un message encodé
		String msg = URLEncoder.encode("Successfully Logged Out!", "UTF-8");
		response.sendRedirect(request.getContextPath() + "/login.jsp?message=" + msg);
	}

	@Override
	protected void doPost(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {
		doGet(request, response);
	}
}
