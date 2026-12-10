package jobs;

import models.Laboratorio;
import models.Perfil;
import models.Professor;
import play.jobs.Job;
import play.jobs.OnApplicationStart;
import play.libs.Crypto;

@OnApplicationStart
public class Inicializador extends Job {

	@Override
	public void doJob() throws Exception {

		if (Laboratorio.count() != 0) {
			return;
		}

		Laboratorio l1 = new Laboratorio();
		l1.nome = "Laboratório de Informática 01";
		l1.ramal = 100;
		l1.save();

		Laboratorio l2 = new Laboratorio();
		l2.nome = "Laboratório de Informática 02";
		l2.ramal = 101;
		l2.save();
		
		Laboratorio l3 = new Laboratorio();
		l3.nome = "Laboratório de Informática 03";
		l3.ramal = 102;
		l3.save();
		
		Laboratorio l4 = new Laboratorio();
		l4.nome = "Laboratório de Química";
		l4.ramal = 103;
		l4.save();
		
		Laboratorio l5 = new Laboratorio();
		l5.nome = "Laboratório de Biologia";
		l5.ramal = 104;
		l5.save();
		
		Laboratorio l6 = new Laboratorio();
		l6.nome = "Laboratório de Línguas";
		l6.ramal = 105;
		l6.save();
		
		Laboratorio l7 = new Laboratorio();
		l7.nome = "Laboratório de Física";
		l7.ramal = 106;
		l7.save();
		
		Laboratorio l8 = new Laboratorio();
		l8.nome = "Laboratório de Redes";
		l8.ramal = 107;
		l8.save();
		
		
		Professor p1 = new Professor();
		p1.nome = "Carlos Almeida Souza";
		p1.email = "carlos.souza@exemplo.com.br";
		p1.matricula = "1000001";
		p1.login = "Carlos";                 
		p1.senha = Crypto.passwordHash("carlos123");                
		p1.perfil = Perfil.PROFESSOR;       //  perfil.PROFESSOR->usuário comum
		p1.save();
		

		Professor p2 = new Professor();
		p2.nome = "Mariana Costa Pereira";
		p2.email = "mariana.pereira@exemplo.com.br";
		p2.matricula = "1000002";
		p2.login = "Mariana";                 
		p2.senha = Crypto.passwordHash("mariana123");                 
		p2.perfil = Perfil.PROFESSOR;       
		p2.save();
		
		Professor p3 = new Professor();
		p3.nome = "Rafael Nunes Barbosa";
		p3.email = "rafael.barbosa@exemplo.com.br";
		p3.matricula = "1000003";
		p3.login = "Rafael";                
		p3.senha = Crypto.passwordHash("rafael123");                 
		p3.perfil = Perfil.PROFESSOR;      
		p3.save();
		
		Professor p4 = new Professor();
		p4.nome = "Juliana Martins Rocha";
		p4.email = "juliana.rocha@exemplo.com.br";
		p4.matricula = "1000004";
		p4.login = "Juliana";                 
		p4.senha = Crypto.passwordHash("juliana123");                 
		p4.perfil = Perfil.PROFESSOR;    
		p4.save();
		
		Professor p5 = new Professor();
		p5.nome = "Eduardo Ferreira Lima";
		p5.email = "eduardo.lima@exemplo.com.br";
		p5.matricula = "1000005";
		p5.login = "Eduardo";                
		p5.senha = Crypto.passwordHash("eduardo123");                 
		p5.perfil = Perfil.PROFESSOR;       
		p5.save();
		
		Professor p6 = new Professor();
		p6.nome = "Patrícia Gomes Teixeira";
		p6.email = "patricia.teixeira@exemplo.com.br";
		p6.matricula = "1000006";
		p6.login = "Patricia";                 
		p6.senha = Crypto.passwordHash("patricia123");                
		p6.perfil = Perfil.PROFESSOR;       
		p6.save();
		
		Professor p7 = new Professor();
		p7.nome = "Thiago Ribeiro Cardoso";
		p7.email = "thiago.cardoso@exemplo.com.br";
		p7.matricula = "1000007";
		p7.login = "Thiago";                 
		p7.senha = Crypto.passwordHash("thiago123");                
		p7.perfil = Perfil.PROFESSOR;       
		p7.save();

		//ADMINISTRADOR: cadastra/remove prof e lab
		Professor p8 = new Professor();
		p8.nome = "Administrador";
		p8.email = "admin@exemplo.com.br";
		p8.matricula = "0000001";
		p8.login = "admin";
		p8.senha = Crypto.passwordHash("admin123");
		p8.perfil = Perfil.ADMIN;
		p8.save();
		
		
		
		
		System.out.println("Inicialização executada com sucesso!");
	}
}