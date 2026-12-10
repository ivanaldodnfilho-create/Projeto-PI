package dto;

import java.text.SimpleDateFormat;

import models.Agendamento;

public class AgendamentoDto {
	
	public Long id;
	public String nomeResponsavel;
	public String email;
	public String professor;
	public String laboratorio;
	public String dataInicio;
	public String horaInicio;
	public String dataFim;
	public String horaFim;
	
	public AgendamentoDto() {
		
	}
	
	public AgendamentoDto(Agendamento a) {
		SimpleDateFormat data = new SimpleDateFormat("dd/MM/yyyy");
		SimpleDateFormat hora = new SimpleDateFormat("HH:mm");

		this.id = a.id;
		this.nomeResponsavel = a.nomeResponsavel;
		this.email = a.email;
		this.professor = a.professor != null ? a.professor.nome : "Sem professor";
		this.laboratorio = a.laboratorio != null ? a.laboratorio.nome : "Sem laboratório";
		this.dataInicio = data.format(a.dataHoraInicio);
		this.horaInicio = hora.format(a.dataHoraInicio);
		this.dataFim = data.format(a.dataHoraFim);
		this.horaFim = hora.format(a.dataHoraFim);
	}

}
