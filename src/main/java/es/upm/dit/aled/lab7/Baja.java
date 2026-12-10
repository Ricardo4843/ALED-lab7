package es.upm.dit.aled.lab7;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.PrintWriter;

/**
 * Servlet implementation class Baja
 */
@WebServlet("/baja")
public class Baja extends HttpServlet {
	private static final long serialVersionUID = 1L;
	
    @Override
    public void init() {
    	if(getServletContext().getAttribute("repo") == null )
    		getServletContext().setAttribute("repo", new PacienteRepository(getServletContext()));
    }
       
    /**
     * @see HttpServlet#HttpServlet()
     */
    public Baja() {
        super();
        // TODO Auto-generated constructor stub
    }

	/**
	 * @see HttpServlet#doGet(HttpServletRequest request, HttpServletResponse response)
	 */
	protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		// 2) Guardar en un String pagina el contenido de baja.html
	    InputStream file = getServletContext().getResourceAsStream("/baja.html");
		InputStreamReader reader1 = new InputStreamReader(file);
		BufferedReader html = new BufferedReader(reader1);
		
		String pagina = "", linea;
		while((linea = html.readLine()) != null)
			pagina += linea;

		// 2) Incluir en el desplegable todos los pacientes registrados (DNI como valor, nombre y apellido como texto)
		PacienteRepository repo = (PacienteRepository) getServletContext().getAttribute("repo");
		String opciones = "";
		for(Paciente p : repo.getPacientes()) {
			opciones += "<option value='" + p.getDni() + "'>" + p.getNombre() + " " + p.getApellido() + "</option>"; 
		}
		pagina = pagina.replace("<option></option>", opciones);
		
		// 2) Devolver la página al cliente
		PrintWriter out = response.getWriter();
		response.setContentType("text/html");
		out.println(pagina);
		out.close();
	}

	/**
	 * @see HttpServlet#doPost(HttpServletRequest request, HttpServletResponse response)
	 */
	protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		// 3a) Recuperar el valor seleccionado por el usuario
		String dni = request.getParameter("paciente");

		// 3b-c) Comprobar si el paciente esta almacenado y eliminarlo si lo estaba
		PacienteRepository repo = (PacienteRepository) getServletContext().getAttribute("repo");
		String mensaje;
		if(repo.findByDni(dni) != null) {
			repo.removePaciente(dni);
			mensaje = "<h2 style='color:green'>Paciente dado de baja</h2>";
		}else {
			mensaje = "<h2 style='color:red'>El paciente no ha podido ser dado de baja</h2>";
		}
		// 3d) Mostrar de nuevo la pagina de baja con los datos actualizados y el mensaje (verde si exito, rojo si error)
	    InputStream file = getServletContext().getResourceAsStream("/baja.html");
		InputStreamReader reader1 = new InputStreamReader(file);
		BufferedReader html = new BufferedReader(reader1);

		String pagina = "", linea;
		while((linea = html.readLine()) != null)
			pagina += linea;

		String opciones = "";
		for(Paciente p : repo.getPacientes()) {
			opciones += "<option value='" + p.getDni() + "'>" + p.getNombre() + " " + p.getApellido() + "</option>"; 
		}
		pagina = pagina.replace("<option></option>", opciones);
		pagina = pagina.replace("<h2></h2>", mensaje);

		// 3d) Devolver la pagina al cliente
		PrintWriter out = response.getWriter();
		response.setContentType("text/html");
		out.println(pagina);
		out.close();
	}

}
