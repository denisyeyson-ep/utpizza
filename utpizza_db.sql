-- WARNING: This schema is for context only and is not meant to be run.
-- Table order and constraints may not be valid for execution.

CREATE TABLE public.cliente
(
    id      bigint GENERATED ALWAYS AS IDENTITY NOT NULL,
    nombre  character varying                   NOT NULL,
    celular character varying                   NOT NULL UNIQUE CHECK (celular::text ~ '^[0-9]{9}$'::text),
    email   character varying CHECK (email::text ~* '^[^@\s]+@[^@\s]+\.[^@\s]+$'::text),
    CONSTRAINT cliente_pkey PRIMARY KEY (id)
);
CREATE TABLE public.zona_delivery
(
    id          bigint GENERATED ALWAYS AS IDENTITY NOT NULL,
    nombre      character varying                   NOT NULL UNIQUE,
    costo_envio numeric                             NOT NULL CHECK (costo_envio >= 0::numeric),
    referencia  character varying,
    activo      boolean                             NOT NULL DEFAULT true,
    CONSTRAINT zona_delivery_pkey PRIMARY KEY (id)
);
CREATE TABLE public.repartidor
(
    id      bigint GENERATED ALWAYS AS IDENTITY NOT NULL,
    nombre  character varying                   NOT NULL,
    celular character varying UNIQUE CHECK (celular::text ~ '^[0-9]{9}$'::text),
    activo  boolean                             NOT NULL DEFAULT true,
    CONSTRAINT repartidor_pkey PRIMARY KEY (id)
);
CREATE TABLE public.categoria
(
    id     bigint GENERATED ALWAYS AS IDENTITY NOT NULL,
    nombre character varying                   NOT NULL UNIQUE,
    activo boolean                             NOT NULL DEFAULT true,
    CONSTRAINT categoria_pkey PRIMARY KEY (id)
);
CREATE TABLE public.producto
(
    id           bigint GENERATED ALWAYS AS IDENTITY NOT NULL,
    nombre       character varying                   NOT NULL,
    descripcion  character varying,
    categoria_id bigint                              NOT NULL,
    activo       boolean                             NOT NULL DEFAULT true,
    CONSTRAINT producto_pkey PRIMARY KEY (id),
    CONSTRAINT producto_categoria_id_fkey FOREIGN KEY (categoria_id) REFERENCES public.categoria (id)
);
CREATE TABLE public.producto_tamano
(
    id          bigint GENERATED ALWAYS AS IDENTITY NOT NULL,
    producto_id bigint                              NOT NULL,
    tamano      character varying                   NOT NULL CHECK (tamano::text = ANY
                                                                    (ARRAY ['PERSONAL'::character varying, 'MEDIANA'::character varying, 'FAMILIAR'::character varying, 'UNICO'::character varying]::text[])),
    precio      numeric                             NOT NULL CHECK (precio > 0::numeric),
    stock       integer                             NOT NULL DEFAULT 0 CHECK (stock >= 0),
    CONSTRAINT producto_tamano_pkey PRIMARY KEY (id),
    CONSTRAINT producto_tamano_producto_id_fkey FOREIGN KEY (producto_id) REFERENCES public.producto (id)
);
CREATE TABLE public.pedido
(
    id                bigint GENERATED ALWAYS AS IDENTITY NOT NULL,
    codigo            character varying                   NOT NULL UNIQUE,
    cliente_id        bigint                              NOT NULL,
    zona_id           bigint,
    repartidor_id     bigint,
    tipo_atencion     character varying                   NOT NULL CHECK (tipo_atencion::text = ANY
                                                                          (ARRAY ['SALON'::character varying, 'DELIVERY'::character varying]::text[])),
    numero_mesa       integer CHECK (numero_mesa > 0),
    direccion_entrega character varying,
    estado            character varying                   NOT NULL DEFAULT 'RECIBIDO'::character varying CHECK (estado::text = ANY
                                                                                                                (ARRAY ['RECIBIDO'::character varying, 'EN_PREPARACION'::character varying, 'LISTO'::character varying, 'EN_REPARTO'::character varying, 'ENTREGADO'::character varying, 'CANCELADO'::character varying]::text[])),
    costo_envio       numeric                             NOT NULL DEFAULT 0 CHECK (costo_envio >= 0::numeric),
    total             numeric                             NOT NULL DEFAULT 0 CHECK (total >= 0::numeric),
    fecha_creacion    timestamp without time zone         NOT NULL DEFAULT now(),
    fecha_entrega     timestamp without time zone,
    CONSTRAINT pedido_pkey PRIMARY KEY (id),
    CONSTRAINT pedido_cliente_id_fkey FOREIGN KEY (cliente_id) REFERENCES public.cliente (id),
    CONSTRAINT pedido_zona_id_fkey FOREIGN KEY (zona_id) REFERENCES public.zona_delivery (id),
    CONSTRAINT pedido_repartidor_id_fkey FOREIGN KEY (repartidor_id) REFERENCES public.repartidor (id)
);
CREATE TABLE public.detalle_pedido
(
    id                 bigint GENERATED ALWAYS AS IDENTITY NOT NULL,
    pedido_id          bigint                              NOT NULL,
    producto_tamano_id bigint                              NOT NULL,
    cantidad           integer                             NOT NULL CHECK (cantidad > 0),
    precio_unitario    numeric                             NOT NULL CHECK (precio_unitario > 0::numeric),
    CONSTRAINT detalle_pedido_pkey PRIMARY KEY (id),
    CONSTRAINT detalle_pedido_pedido_id_fkey FOREIGN KEY (pedido_id) REFERENCES public.pedido (id),
    CONSTRAINT detalle_pedido_producto_tamano_id_fkey FOREIGN KEY (producto_tamano_id) REFERENCES public.producto_tamano (id)
);


/*************************
  INSERTAR DATOS DE PRUEBA
*************************/

--ZONAS DE DELIVERY
INSERT INTO zona_delivery (nombre, costo_envio, referencia, activo)
VALUES ('Carabayllo Cercado', 4.00, 'Alrededores de la Plaza de Armas', true),
       ('Santa Isabel', 5.00, 'Sector Santa Isabel', true),
       ('El Progreso', 6.00, 'Sector El Progreso', true),
       ('Punchauca', 8.00, 'Zona Punchauca', true),
       ('Trapiche', 10.00, 'Zona Trapiche - Valle Chillón', true);

--REPARTIDORES
INSERT INTO repartidor (nombre, celular, activo)
VALUES ('Luis Ramirez Soto', '987654321', true),
       ('Carlos Mendoza Vega', '986543210', true),
       ('Jhon Quispe Huaman', '985432109', true),
       ('Miguel Torres Ccori', '984321098', true),
       ('Kevin Flores Paredes', '983210987', true),
       ('Diego Salazar Rojas', '982109876', true),
       ('Anderson Cruz Mamani', '981098765', true),
       ('Brayan Castillo Leon', '980987654', true);

--CATEGORIAS
INSERT INTO public.categoria (nombre, activo)
VALUES ('PIZZAS CLÁSICAS', true);
INSERT INTO public.categoria (nombre, activo)
VALUES ('PIZZAS ESPECIALES', true);
INSERT INTO public.categoria (nombre, activo)
VALUES ('BEBIDAS', true);
INSERT INTO public.categoria (nombre, activo)
VALUES ('COMPLEMENTOS', true);
INSERT INTO public.categoria (nombre, activo)
VALUES ('NNN', false);

--CLIENTES
INSERT INTO public.cliente (nombre, celular, email)
VALUES ('Luis Ramos Vargas', '913627592', 'luisramos1@hotmail.com');
INSERT INTO public.cliente (nombre, celular, email)
VALUES ('Carlos Gutierrez Diaz', '913675863', 'carlosgutierrez2@outlook.com');
INSERT INTO public.cliente (nombre, celular, email)
VALUES ('Jose Soto Garcia', '913724134', 'josesoto3@gmail.com');
INSERT INTO public.cliente (nombre, celular, email)
VALUES ('Miguel Espinoza Gutierrez', '913772405', 'miguelespinoza4@hotmail.com');
INSERT INTO public.cliente (nombre, celular, email)
VALUES ('Juan Mamani Campos', '913820676', 'juanmamani5@outlook.com');
INSERT INTO public.cliente (nombre, celular, email)
VALUES ('Pedro Castillo Chavez', '913868947', null);
INSERT INTO public.cliente (nombre, celular, email)
VALUES ('Diego Cruz Salazar', '913917218', null);
INSERT INTO public.cliente (nombre, celular, email)
VALUES ('Andres Aguilar Espinoza', '913965489', null);
INSERT INTO public.cliente (nombre, celular, email)
VALUES ('Jorge Garcia Mendoza', '914013760', null);
INSERT INTO public.cliente (nombre, celular, email)
VALUES ('Victor Rojas Ccori', '914062031', 'victorrojas10@hotmail.com');
INSERT INTO public.cliente (nombre, celular, email)
VALUES ('Marco Salazar Flores', '914110302', 'marcosalazar11@outlook.com');

--PRODUCTOS
INSERT INTO public.producto (nombre, descripcion, categoria_id, activo)
VALUES ('Margarita', 'Salsa de tomate, mozzarella y albahaca fresca', 1, true);
INSERT INTO public.producto (nombre, descripcion, categoria_id, activo)
VALUES ('Pepperoni', 'Mozzarella y abundante pepperoni', 1, true);
INSERT INTO public.producto (nombre, descripcion, categoria_id, activo)
VALUES ('Hawaiana', 'Jamón, piña y mozzarella', 1, true);
INSERT INTO public.producto (nombre, descripcion, categoria_id, activo)
VALUES ('Americana', 'Jamón, tocino y mozzarella', 1, true);
INSERT INTO public.producto (nombre, descripcion, categoria_id, activo)
VALUES ('Suprema', 'Pepperoni, jamón, pimiento, cebolla y aceituna', 2, true);
INSERT INTO public.producto (nombre, descripcion, categoria_id, activo)
VALUES ('Vegetariana', 'Pimiento, champiñón, cebolla, aceituna y choclo', 1, true);
INSERT INTO public.producto (nombre, descripcion, categoria_id, activo)
VALUES ('Carnes', 'Pepperoni, jamón, chorizo y tocino', 2, true);
INSERT INTO public.producto (nombre, descripcion, categoria_id, activo)
VALUES ('Cuatro Quesos', 'Mozzarella, parmesano, edam y queso azul', 2, true);
INSERT INTO public.producto (nombre, descripcion, categoria_id, activo)
VALUES ('BBQ Pollo', 'Pollo, salsa BBQ, cebolla y mozzarella', 2, true);
INSERT INTO public.producto (nombre, descripcion, categoria_id, activo)
VALUES ('Pollo con Champiñones', 'Pollo deshilachado, champiñones y mozzarella', 2, true);
INSERT INTO public.producto (nombre, descripcion, categoria_id, activo)
VALUES ('Peruana', 'Chorizo, cebolla morada, aceituna y toque de ají amarillo', 2, true);
INSERT INTO public.producto (nombre, descripcion, categoria_id, activo)
VALUES ('Lomo Saltado', 'Lomo fino salteado, cebolla, tomate y papas al hilo', 2, true);
INSERT INTO public.producto (nombre, descripcion, categoria_id, activo)
VALUES ('Inca Kola 500 ml', 'Botella personal', 4, true);
INSERT INTO public.producto (nombre, descripcion, categoria_id, activo)
VALUES ('Coca-Cola 500 ml', 'Botella personal', 4, true);
INSERT INTO public.producto (nombre, descripcion, categoria_id, activo)
VALUES ('Inca Kola 1.5 L', 'Botella familiar', 4, true);
INSERT INTO public.producto (nombre, descripcion, categoria_id, activo)
VALUES ('Coca-Cola 1.5 L', 'Botella familiar', 4, true);
INSERT INTO public.producto (nombre, descripcion, categoria_id, activo)
VALUES ('Chicha Morada 1 L', 'Jarra de chicha morada casera', 4, true);
INSERT INTO public.producto (nombre, descripcion, categoria_id, activo)
VALUES ('Limonada Frozen', 'Vaso de 500 ml', 4, true);
INSERT INTO public.producto (nombre, descripcion, categoria_id, activo)
VALUES ('Agua Mineral 500 ml', 'Con o sin gas', 4, true);
INSERT INTO public.producto (nombre, descripcion, categoria_id, activo)
VALUES ('Cerveza Cusqueña', 'Botella 330 ml', 4, true);
INSERT INTO public.producto (nombre, descripcion, categoria_id, activo)
VALUES ('Pan al Ajo', 'Pan artesanal con mantequilla de ajo', 3, true);
INSERT INTO public.producto (nombre, descripcion, categoria_id, activo)
VALUES ('Alitas BBQ x6', 'Seis alitas bañadas en salsa BBQ', 3, true);
INSERT INTO public.producto (nombre, descripcion, categoria_id, activo)
VALUES ('Palitos de Queso', 'Seis palitos de mozzarella con salsa', 3, true);
INSERT INTO public.producto (nombre, descripcion, categoria_id, activo)
VALUES ('Papas Fritas', 'Porción mediana con cremas', 3, true);
INSERT INTO public.producto (nombre, descripcion, categoria_id, activo)
VALUES ('Ensalada César', 'Lechuga, pollo, crutones y parmesano', 3, true);
INSERT INTO public.producto (nombre, descripcion, categoria_id, activo)
VALUES ('Brownie con Helado', 'Brownie tibio con helado de vainilla', 3, true);
INSERT INTO public.producto (nombre, descripcion, categoria_id, activo)
VALUES ('Cheesecake de Maracuyá', 'Porción individual', 3, true);
INSERT INTO public.producto (nombre, descripcion, categoria_id, activo)
VALUES ('Churros con Manjar', 'Seis churros con manjarblanco', 3, true);
INSERT INTO public.producto (nombre, descripcion, categoria_id, activo)
VALUES ('Helado Artesanal', 'Dos bolas a elección', 3, true);

--PRODUCTOS TAMAÑOS
INSERT INTO public.producto_tamano (producto_id, tamano, precio, stock)
VALUES (1, 'PERSONAL', 16.00, 73);
INSERT INTO public.producto_tamano (producto_id, tamano, precio, stock)
VALUES (1, 'MEDIANA', 28.00, 64);
INSERT INTO public.producto_tamano (producto_id, tamano, precio, stock)
VALUES (1, 'FAMILIAR', 42.00, 38);
INSERT INTO public.producto_tamano (producto_id, tamano, precio, stock)
VALUES (2, 'PERSONAL', 20.00, 30);
INSERT INTO public.producto_tamano (producto_id, tamano, precio, stock)
VALUES (2, 'MEDIANA', 34.00, 64);
INSERT INTO public.producto_tamano (producto_id, tamano, precio, stock)
VALUES (2, 'FAMILIAR', 52.00, 39);
INSERT INTO public.producto_tamano (producto_id, tamano, precio, stock)
VALUES (3, 'PERSONAL', 19.00, 73);
INSERT INTO public.producto_tamano (producto_id, tamano, precio, stock)
VALUES (3, 'MEDIANA', 33.00, 73);
INSERT INTO public.producto_tamano (producto_id, tamano, precio, stock)
VALUES (3, 'FAMILIAR', 50.00, 48);
INSERT INTO public.producto_tamano (producto_id, tamano, precio, stock)
VALUES (4, 'PERSONAL', 20.00, 20);
INSERT INTO public.producto_tamano (producto_id, tamano, precio, stock)
VALUES (4, 'MEDIANA', 35.00, 39);
INSERT INTO public.producto_tamano (producto_id, tamano, precio, stock)
VALUES (4, 'FAMILIAR', 53.00, 68);
INSERT INTO public.producto_tamano (producto_id, tamano, precio, stock)
VALUES (5, 'PERSONAL', 24.00, 59);
INSERT INTO public.producto_tamano (producto_id, tamano, precio, stock)
VALUES (5, 'MEDIANA', 40.00, 70);
INSERT INTO public.producto_tamano (producto_id, tamano, precio, stock)
VALUES (5, 'FAMILIAR', 60.00, 35);
INSERT INTO public.producto_tamano (producto_id, tamano, precio, stock)
VALUES (6, 'PERSONAL', 19.00, 53);
INSERT INTO public.producto_tamano (producto_id, tamano, precio, stock)
VALUES (6, 'MEDIANA', 32.00, 16);
INSERT INTO public.producto_tamano (producto_id, tamano, precio, stock)
VALUES (6, 'FAMILIAR', 49.00, 52);
INSERT INTO public.producto_tamano (producto_id, tamano, precio, stock)
VALUES (7, 'PERSONAL', 24.00, 23);
INSERT INTO public.producto_tamano (producto_id, tamano, precio, stock)
VALUES (7, 'MEDIANA', 41.00, 44);
INSERT INTO public.producto_tamano (producto_id, tamano, precio, stock)
VALUES (7, 'FAMILIAR', 62.00, 32);
INSERT INTO public.producto_tamano (producto_id, tamano, precio, stock)
VALUES (8, 'PERSONAL', 23.00, 61);
INSERT INTO public.producto_tamano (producto_id, tamano, precio, stock)
VALUES (8, 'MEDIANA', 39.00, 22);
INSERT INTO public.producto_tamano (producto_id, tamano, precio, stock)
VALUES (8, 'FAMILIAR', 58.00, 21);
INSERT INTO public.producto_tamano (producto_id, tamano, precio, stock)
VALUES (9, 'PERSONAL', 22.00, 54);
INSERT INTO public.producto_tamano (producto_id, tamano, precio, stock)
VALUES (9, 'MEDIANA', 37.00, 32);
INSERT INTO public.producto_tamano (producto_id, tamano, precio, stock)
VALUES (9, 'FAMILIAR', 56.00, 54);
INSERT INTO public.producto_tamano (producto_id, tamano, precio, stock)
VALUES (10, 'PERSONAL', 21.00, 66);
INSERT INTO public.producto_tamano (producto_id, tamano, precio, stock)
VALUES (10, 'MEDIANA', 36.00, 55);
INSERT INTO public.producto_tamano (producto_id, tamano, precio, stock)
VALUES (10, 'FAMILIAR', 54.00, 33);
INSERT INTO public.producto_tamano (producto_id, tamano, precio, stock)
VALUES (11, 'PERSONAL', 22.00, 15);
INSERT INTO public.producto_tamano (producto_id, tamano, precio, stock)
VALUES (11, 'MEDIANA', 38.00, 70);
INSERT INTO public.producto_tamano (producto_id, tamano, precio, stock)
VALUES (11, 'FAMILIAR', 57.00, 44);
INSERT INTO public.producto_tamano (producto_id, tamano, precio, stock)
VALUES (12, 'PERSONAL', 25.00, 33);
INSERT INTO public.producto_tamano (producto_id, tamano, precio, stock)
VALUES (12, 'MEDIANA', 42.00, 58);
INSERT INTO public.producto_tamano (producto_id, tamano, precio, stock)
VALUES (12, 'FAMILIAR', 64.00, 28);
INSERT INTO public.producto_tamano (producto_id, tamano, precio, stock)
VALUES (13, 'UNICO', 4.00, 72);
INSERT INTO public.producto_tamano (producto_id, tamano, precio, stock)
VALUES (14, 'UNICO', 4.00, 70);
INSERT INTO public.producto_tamano (producto_id, tamano, precio, stock)
VALUES (39, 'UNICO', 9.00, 59);
INSERT INTO public.producto_tamano (producto_id, tamano, precio, stock)
VALUES (40, 'UNICO', 9.00, 15);
INSERT INTO public.producto_tamano (producto_id, tamano, precio, stock)
VALUES (41, 'UNICO', 12.00, 71);
INSERT INTO public.producto_tamano (producto_id, tamano, precio, stock)
VALUES (42, 'UNICO', 8.00, 70);
INSERT INTO public.producto_tamano (producto_id, tamano, precio, stock)
VALUES (43, 'UNICO', 3.00, 54);
INSERT INTO public.producto_tamano (producto_id, tamano, precio, stock)
VALUES (44, 'UNICO', 8.00, 50);
INSERT INTO public.producto_tamano (producto_id, tamano, precio, stock)
VALUES (45, 'UNICO', 10.00, 60);
INSERT INTO public.producto_tamano (producto_id, tamano, precio, stock)
VALUES (46, 'UNICO', 18.00, 45);
INSERT INTO public.producto_tamano (producto_id, tamano, precio, stock)
VALUES (47, 'UNICO', 14.00, 67);
INSERT INTO public.producto_tamano (producto_id, tamano, precio, stock)
VALUES (48, 'UNICO', 10.00, 24);
INSERT INTO public.producto_tamano (producto_id, tamano, precio, stock)
VALUES (49, 'UNICO', 14.00, 39);
INSERT INTO public.producto_tamano (producto_id, tamano, precio, stock)
VALUES (50, 'UNICO', 9.00, 40);
INSERT INTO public.producto_tamano (producto_id, tamano, precio, stock)
VALUES (51, 'UNICO', 12.00, 23);
INSERT INTO public.producto_tamano (producto_id, tamano, precio, stock)
VALUES (52, 'UNICO', 10.00, 66);
INSERT INTO public.producto_tamano (producto_id, tamano, precio, stock)
VALUES (53, 'UNICO', 8.00, 69);