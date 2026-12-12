package models;

import java.util.Date;
import java.util.List;

import javax.persistence.Entity;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import javax.persistence.LockModeType;
import javax.persistence.ManyToOne;

import exceptions.AgendamentoConflitanteException;
import play.data.validation.Email;
import play.data.validation.MinSize;
import play.data.validation.Required;
import play.db.jpa.JPA;
import play.db.jpa.Model;

@Entity
public class Agendamento extends Model {

	@Required
	@MinSize(5)
	public String nomeResponsavel;

	@Email
	@Required
	public String email;

	@Required
	public Date dataHoraInicio;

	@Required
	public Date dataHoraFim;

	@Required
	@ManyToOne
	public Laboratorio laboratorio;

	@Required
	@ManyToOne
	public Professor professor;

	@Enumerated(EnumType.STRING)
	public Status status;

	public Agendamento() {
		this.status = Status.ATIVO;
	}

	
	public static boolean existeConflitoDeHorario(Laboratorio laboratorio, Date dataHoraInicio,
			Date dataHoraFim, Long idAtual) {

		if (laboratorio == null || laboratorio.id == null || dataHoraInicio == null || dataHoraFim == null) {
			return false;
		}

		String query = "laboratorio.id = ?1 and status != ?2 and dataHoraInicio < ?3 and dataHoraFim > ?4"
				+ (idAtual != null ? " and id != ?5" : "");

		List<Agendamento> conflitantes;
		if (idAtual != null) {
			conflitantes = Agendamento.find(query, laboratorio.id, Status.INATIVO,
					dataHoraFim, dataHoraInicio, idAtual).fetch();
		} else {
			conflitantes = Agendamento.find(query, laboratorio.id, Status.INATIVO,
					dataHoraFim, dataHoraInicio).fetch();
		}

		return !conflitantes.isEmpty();
	}

	// Valida o período: fim deve ser posterior ao início e o início não pode estar no passado.
	// Retorna null se estiver tudo certo, ou um mapa campo -> mensagem de erro.
	public java.util.Map<String, String> validarPeriodo() {
		java.util.Map<String, String> erros = new java.util.LinkedHashMap<String, String>();
		if (dataHoraInicio == null || dataHoraFim == null) {
			return erros; // @Required já cuida dos campos vazios
		}
		if (!dataHoraFim.after(dataHoraInicio)) {
			erros.put("agendamento.dataHoraFim",
					"A data/hora de fim deve ser posterior à data/hora de início.");
		}
		// compara a partir do minuto atual (o formulário não tem segundos)
		java.util.Calendar c = java.util.Calendar.getInstance();
		c.set(java.util.Calendar.SECOND, 0);
		c.set(java.util.Calendar.MILLISECOND, 0);
		if (dataHoraInicio.before(c.getTime())) {
			erros.put("agendamento.dataHoraInicio",
					"Não é permitido agendar em uma data/hora que já passou.");
		}
		return erros;
	}

	// Deve ser chamado na mesma transação que grava o agendamento.
	// Faz lock pessimista no laboratório (SELECT ... FOR UPDATE), mantido até o commit.
	// Assim, duas requisições simultâneas para o mesmo laboratório são serializadas:
	// a segunda só verifica o conflito depois que a primeira já gravou.
	public void validarConflitoDeHorario() {
		if (this.laboratorio != null && this.laboratorio.id != null) {
			JPA.em().find(Laboratorio.class, this.laboratorio.id, LockModeType.PESSIMISTIC_WRITE);
		}
		if (existeConflitoDeHorario(this.laboratorio, this.dataHoraInicio, this.dataHoraFim, this.id)) {
			throw new AgendamentoConflitanteException(
					"Não será possível agendar o laboratório nesse horário, "
					+ "pois já existe um agendamento para o laboratório "
					+ (this.laboratorio != null ? "'" + this.laboratorio.nome + "' " : "")
					+ "nesse período. Verifique a disponibilidade e tente outro horário.");
		}
	}
}