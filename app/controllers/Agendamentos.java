package controllers;

import java.util.ArrayList;
import java.util.List;

import dto.AgendamentoDto;
import exceptions.AgendamentoConflitanteException;
import models.Agendamento;
import models.Laboratorio;
import models.Professor;
import models.Status;
import play.data.validation.Valid;
import play.mvc.Controller;
import play.mvc.With;
import security.Administrador;
import security.Seguranca;
import java.util.Date;

@With(Seguranca.class) //faz com que  TODAS as actions desta classe exigem login
public class Agendamentos extends Controller {

	@Administrador
	public static void form() {
		Agendamento a = new Agendamento();
		List<Laboratorio> laboratorios = Laboratorio.listarAtivos();
		List<Professor> professores = Professor.listarAtivos();
		render(a, laboratorios, professores);
	}

	@Administrador
	public static void editar(Long id) {
		Agendamento a = Agendamento.findById(id);
		List<Laboratorio> laboratorios = Laboratorio.listarAtivos();
		List<Professor> professores = Professor.listarAtivos();
		renderTemplate("Agendamentos/form.html", a, laboratorios, professores);
	}

	public static void listar(String termo) { //action trocada, agora só tem a assinatura, a action de listar foi colocada em listarAjax
		render(termo);
	}
	
	public static void listarAjax(String termo) {
		//action que estava em listar estar aqui agora
		List<Agendamento> agendamentos = null;
		if (termo == null) {
			agendamentos = Agendamento.find("status != ?1", Status.INATIVO).fetch();
		} else {
			agendamentos = Agendamento.find(
				"status != ?1 and (lower(nomeResponsavel) like ?2 or lower(email) like ?2)",
				Status.INATIVO, "%" + termo.toLowerCase() + "%").fetch();
		}
		// Converte para DTO e devolve em JSON
		List<AgendamentoDto> dtos = new ArrayList<AgendamentoDto>();
		for (Agendamento a : agendamentos) {
			dtos.add(new AgendamentoDto(a));
		}
		renderJSON(dtos);
	}
	// Verifica se já existe agendamento no laboratório nesse período
	@Administrador
	public static void verificarConflito(Long laboratorioId, Date inicio, Date fim, Long idAtual) {
		Laboratorio lab = Laboratorio.findById(laboratorioId);
		boolean conflito = Agendamento.existeConflitoDeHorario(lab, inicio, fim, idAtual);
		renderJSON("{\"conflito\": " + conflito + "}");
	}
		

	
	public static void detalhar(Long id) {
		Agendamento agendamento = Agendamento.findById(id);
		render(agendamento);
	}

	@Administrador
	public static void salvar(@Valid Agendamento agendamento) {
		// fim > início e bloqueio de datas passadas
		for (java.util.Map.Entry<String, String> erro : agendamento.validarPeriodo().entrySet()) {
			validation.addError(erro.getKey(), erro.getValue());
		}
		if (validation.hasErrors()) {
			Agendamento a = agendamento;
			List<Laboratorio> laboratorios = Laboratorio.listarAtivos();
			List<Professor> professores = Professor.listarAtivos();
			renderTemplate("Agendamentos/form.html", a, laboratorios, professores);
		}

		agendamento.nomeResponsavel = agendamento.nomeResponsavel.toUpperCase();
		agendamento.email = agendamento.email.toLowerCase();

		try {
			// verificação + gravação na mesma transação, com lock no laboratório (evita concorrência)
			agendamento.validarConflitoDeHorario();
			agendamento.save();
		} catch (AgendamentoConflitanteException e) {
			play.db.jpa.JPA.setRollbackOnly(); // descarta alterações na entidade (ex.: edição)
			flash.error(e.getMessage());
			Agendamento a = agendamento;
			List<Laboratorio> laboratorios = Laboratorio.listarAtivos();
			List<Professor> professores = Professor.listarAtivos();
			renderTemplate("Agendamentos/form.html", a, laboratorios, professores);
			return;
		}

		flash.success("Agendamento cadastrado com sucesso!");
		listar(null);
	}

	@Administrador //tem que ser ADMIN
	public static void remover(Long id) {
		Agendamento agendamento = Agendamento.findById(id);
		agendamento.status = Status.INATIVO;
		agendamento.save();
		
		flash.success("Agendamento removido com sucesso!");
		listar(null);
	}
}