create database if not exists db_lavacao_2025;
use db_lavacao_2025;

create table cor(
                    id int not null auto_increment,
                    nome varchar(50) not null,
                    constraint pk_cor primary key(id)
) engine = InnoDB;

insert into cor(nome) value ("Vermelho");
insert into cor(nome) value ("Azul");
select * from cor;

create table marca(
                      id int not null auto_increment,
                      nome varchar(50) not null,
                      constraint pk_marca primary key(id)
) engine = InnoDB;

insert into marca(nome) value ("Volkswagen");
insert into marca(nome) value ("Chevrolet");
select * from marca;

create table servico(
                        id int not null auto_increment,
                        descricao varchar(50) not null,
                        valor double not null,
                        pontos int default 10,
                        categoria ENUM('TODAS', 'PEQUENO', 'MEDIO', 'GRANDE', 'MOTO', 'PADRAO') NOT NULL default 'PADRAO',
                        constraint pk_servico primary key(id)
) engine = InnoDB;

insert into servico(descricao, valor) values("Lavação Simples", "80.00");
insert into servico(descricao, valor) values("Lavação Com Cera", "90.00");
select * from servico;

create table modelo(
                       id int not null auto_increment,
                       descricao varchar(50) not null,
                       id_marca int not null,
                       categoria ENUM('PEQUENO', 'MEDIO', 'GRANDE', 'MOTO', 'PADRAO') NOT NULL default 'PADRAO',
                       constraint pk_modelo primary key(id),
                       constraint fk_modelo_marca foreign key(id_marca) references marca(id)
) engine = InnoDB;

create table motor(
                      id_modelo int not null references modelo(id),
                      potencia int not null default 0,
                      combustivel enum('GASOLINA', 'ETANOL', 'FLEX', 'DIESEL', 'GNV', 'OUTRO') not null default'OUTRO',
                      constraint pk_motor primary key(id_modelo),
                      constraint fk_motor_modelo foreign key(id_modelo) references modelo(id) on delete cascade on update cascade
) engine = InnoDB;

insert into modelo(descricao, id_marca) values("Fox", 1);
insert into motor(id_modelo) (select max(id) from modelo);
insert into modelo(descricao, id_marca) values("Onix", 2);
insert into motor(id_modelo) (select max(id) from modelo);
select * from motor;
select * from modelo;

create table cliente(
                        id int not null auto_increment,
                        nome varchar(200) not null,
                        celular varchar(15) not null,
                        email varchar(50) not null,
                        data_cadastro date,
                        constraint pk_cliente primary key(id)
) engine = InnoDB;

create table pessoa_fisica(
                              id_cliente int not null references cliente(id),
                              cpf varchar(11) not null,
                              data_nascimento date,
                              constraint pk_pessoa_fisica primary key(id_cliente),
                              constraint fk_pessoa_fisica_cliente foreign key(id_cliente) references cliente(id) on delete cascade on update cascade
) engine = InnoDB;

create table pessoa_juridica(
                                id_cliente int not null references cliente(id),
                                cnpj varchar(20) not null,
                                inscricao_estadual varchar(50) not null,
                                constraint pk_pessoa_juridica primary key(id_cliente),
                                constraint fk_pessoa_juridica_cliente foreign key(id_cliente) references cliente(id) on delete cascade on update cascade
) engine = InnoDB;

insert into cliente(nome, celular, email) values("Andressa Ataides", "48988888888", "dessa@gmail.com");
insert into pessoa_fisica(id_cliente, cpf) values((SELECT max(id) FROM cliente), "11111111100");
insert into cliente(nome, celular, email) values("IFSC", "48999999999", "ifsc@gmail.com");
insert into pessoa_juridica(id_cliente, cnpj, inscricao_estadual) values((SELECT max(id) FROM cliente), "11402887000241", "062244911.00-96");

select * from pessoa_fisica;
select * from pessoa_juridica;
select * from cliente;

create table veiculo(
                        id int not null auto_increment,
                        placa varchar(7) not null,
                        observacoes varchar(500),
                        id_cor int not null,
                        id_modelo int not null,
                        id_cliente int not null,
                        constraint pk_veiculo primary key(id),
                        constraint fk_veiculo_cor foreign key(id_cor) references cor(id),
                        constraint fk_veiculo_modelo foreign key(id_modelo) references modelo(id),
                        constraint fk_veiculo_cliente foreign key(id_cliente) references cliente(id)
) engine = InnoDB;

insert into veiculo(placa, id_cor, id_modelo, id_cliente) values("MDS1969", 2, 1, 1);
insert into veiculo(placa, id_cor, id_modelo, id_cliente) values("POO2025", 1, 2, 2);
select * from veiculo;

create table ordem_servico(
                              numero int auto_increment not null,
                              total double not null,
                              agenda date not null,
                              desconto double,
                              status enum('ABERTA','FECHADA','CANCELADA') not null default 'ABERTA',
                              id_veiculo int not null,
                              constraint pk_ordem_servico primary key(numero),
                              constraint fk_ordem_servico_veiculo foreign key(id_veiculo) references veiculo(id)
) engine = InnoDB;

create table item_os(
                        id int not null auto_increment,
                        valor_servico double not null,
                        observacoes varchar(500),
                        id_servico int not null,
                        numero_ordem_servico int not null,
                        constraint pk_item_os primary key(id),
                        constraint fk_id_servico foreign key(id_servico) references servico(id),
                        constraint fk_item_os_numero_ordem_servico foreign key(numero_ordem_servico) references ordem_servico(numero) on delete cascade
) engine = InnoDB;

insert into ordem_servico(total, agenda, status, id_veiculo) values('150.00','2025-07-19','FECHADA','1');
insert into item_os(valor_servico, observacoes, id_servico, numero_ordem_servico) values('100.00','Muito sujo','2',(SELECT max(numero) FROM ordem_servico));
insert into item_os(valor_servico, observacoes, id_servico, numero_ordem_servico) values('50.00','NA','1',(SELECT max(numero) FROM ordem_servico));

insert into ordem_servico(total, agenda, status, id_veiculo) values('100.00','2025-07-20','FECHADA','1');
insert into item_os(valor_servico, observacoes, id_servico, numero_ordem_servico) values('50.00','Pouco sujo','1',(SELECT max(numero) FROM ordem_servico));
insert into item_os(valor_servico, observacoes, id_servico, numero_ordem_servico) values('50.00','NA','2',(SELECT max(numero) FROM ordem_servico));

select * from ordem_servico;
select * from item_os;