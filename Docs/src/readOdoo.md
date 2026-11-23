# Шпаргалка Odoo (v2)

## 1. Структура модуля (Каркас)

Создайте папку модуля (например, `mi_modulo`) внутри `custom_addons` со следующей структурой:

```java
mi_modulo/
├── __init__.py               # from . import models
├── __manifest__.py           # Паспорт модуля
├── models/
│   ├── __init__.py           # from . import curso, alumno
│   ├── curso.py              # Модель 1
│   └── alumno.py             # Модель 2
├── security/
│   └── ir.model.access.csv   # Права доступа (обязательно!)
└── views/
    └── curso_views.xml       # Интерфейс, Action и Меню
```

Команда `scaffold` идеально подходит для экзамена, если нужно **создать новый модуль с нуля** — она за секунду генерирует весь каркас (папки `models`, `views`, `security`, файлы `__manifest__.py`, `__init__.py` и т.д.).

```python
./odoo-bin scaffold имя_модуля custom_addons/

# Например: ./odoo-bin scaffold biblioteca custom_addons/
```

**Важно:** `scaffold` запускают **только один раз для нового модуля**. Если запустить его повторно для уже существующего модуля (`academia`), он выдаст ошибку, так как папка уже есть. Чтобы добавить модели в *существующий* модуль, файлы правятся вручную.

`__manifest__.py` (шаблон):

```python
{
    'name': 'Название модуля',
    'version': '1.0',
    'depends': ['base'],
    'data': [
        'security/ir.model.access.csv',
        'views/curso_views.xml',
    ],
    'installable': True,
    'application': True,
}
```

**Важно:** Файл `ir.model.access.csv` всегда ставьте в списке `data` **выше**, чем файлы из `views/`.

## 2. Создание моделей и связей (Python)

Все модели наследуются от `models.Model`. Имя таблицы в PostgreSQL создается автоматически: точка в `_name` меняется на нижнее подчеркивание (`academia.curso` $\rightarrow$ `academia_curso`).

**Шпаргалка по связям (главное на экзамене)**

| Тип связи | Имя поля | Что делает в БД | Обязательные аргументы |
| --- | --- | --- | --- |
| Many2one | *_id | Создает Foreign Key (колонку) | ('модель.цель', string=...) |
| One2many | *_ids | Не создает колонку (виртуальная) | ('модель.цель', 'обратное_поле_m2o', string=...) |
| Many2many | *_ids | Создает промежуточную таблицу | ('модель.цель', string=...) |

> **Золотое правило One2many:** Вы не можете создать `One2many`, если в связанной модели нет парного поля `Many2one`.
> 

### Пример кода двух связанных моделей

**Файл `models/curso.py` (сторона «Один»):**

```python
from odoo import models, fields, api
from odoo.exceptions import ValidationError

class Curso(models.Model):
    _name = 'academia.curso'
    _description = 'Curso'

    # Поле 'name' используется Odoo как главное по умолчанию
    # (если назвали иначе, например 'nombre', добавьте _rec_name = 'nombre')
    name = fields.Char(string='Название', required=True)
    codigo = fields.Char(string='Код', required=True, copy=False)
    activo = fields.Boolean(string='Активен', default=True)
    fecha_inicio = fields.Date(string='Дата начала')
    estado = fields.Selection([
        ('borrador', 'Черновик'),
        ('en_curso', 'В процессе'),
        ('finalizado', 'Завершен'),
    ], string='Статус', default='borrador')

    # СВЯЗЬ One2many: Один курс -> Много студентов
    # 'curso_id' — точное имя поля Many2one из модели academia.alumno
    alumno_ids = fields.One2many('academia.alumno', 'curso_id', string='Студенты')

    # Вычисляемое поле (если попросят на экзамене)
    alumnos_count = fields.Integer(string='Кол-во', compute='_compute_alumnos_count', store=True)

    @api.depends('alumno_ids')
    def _compute_alumnos_count(self):
        for record in self:
            record.alumnos_count = len(record.alumno_ids)

    # SQL-ограничение (уникальность)
    _sql_constraints = [
        ('codigo_unico', 'UNIQUE(codigo)', 'Код должен быть уникальным!')
    ]
```

Файл `models/alumno.py` (сторона «Много»):

```python
from odoo import models, fields

class Alumno(models.Model):
    _name = 'academia.alumno'
    _description = 'Alumno'

    name = fields.Char(string='Имя', required=True)
    email = fields.Char(string='Email')

    # СВЯЗЬ Many2one: Много студентов -> Один курс
    curso_id = fields.Many2one('academia.curso', string='Курс', ondelete='set null')
```

## 3. Права доступа (`security/ir.model.access.csv`)

Без этого файла модели не появятся в интерфейсе, а в логах будет `WARNING`.

```python
id,name,model_id:id,group_id:id,perm_read,perm_write,perm_create,perm_unlink
access_academia_curso,access.academia.curso,model_academia_curso,,1,1,1,1
access_academia_alumno,access.academia.alumno,model_academia_alumno,,1,1,1,1
```

• **Формула для `model_id:id`:** `model_` + имя модели с подчеркиваниями (`academia.curso` $\rightarrow$ `model_academia_curso`).
• Пустое поле `group_id:id` (две запятые подряд `,,`) дает доступ всем пользователям.

## **4. Интерфейс, Action и Меню (`views/curso_views.xml`)**

Минимальный рабочий комплект: **Список (Tree)** + **Карточка (Form)** + **Действие (Action)** + **Меню (Menuitem)**.

```xml
<?xml version="1.0" encoding="utf-8"?>
<odoo>
    <!-- 1. Список (Tree) -->
    <record id="view_curso_tree" model="ir.ui.view">
        <field name="name">academia.curso.tree</field>
        <field name="model">academia.curso</field>
        <field name="arch" type="xml">
            <tree>
                <field name="name"/>
                <field name="codigo"/>
                <field name="estado"/>
                <field name="alumnos_count"/>
            </tree>
        </field>
    </record>

    <!-- 2. Карточка (Form) -->
    <record id="view_curso_form" model="ir.ui.view">
        <field name="name">academia.curso.form</field>
        <field name="model">academia.curso</field>
        <field name="arch" type="xml">
            <form>
                <sheet>
                    <group>
                        <field name="name"/>
                        <field name="codigo"/>
                        <field name="fecha_inicio"/>
                        <field name="estado"/>
                    </group>
                    <!-- Вкладка со связанными записями One2many -->
                    <notebook>
                        <page string="Студенты">
                            <field name="alumno_ids"/>
                        </page>
                    </notebook>
                </sheet>
            </form>
        </field>
    </record>

    <!-- 3. Действие (Action) -->
    <record id="action_academia_curso" model="ir.actions.act_window">
        <field name="name">Курсы</field>
        <field name="res_model">academia.curso</field>
        <field name="view_mode">tree,form</field>
    </record>

    <!-- 4. Меню -->
    <menuitem id="menu_academia_root" name="Academia" sequence="10"/>
    <menuitem id="menu_academia_curso" name="Курсы" parent="menu_academia_root" action="action_academia_curso" sequence="10"/>
</odoo>
```

## **5. Запуск и проверка (Алгоритм на экзамене)**

1. Проверьте `models/__init__.py` — импортированы ли **все** новые `.py` файлы.
2. Проверьте `__manifest__.py` — добавлены ли **все** новые `.csv` и `.xml` файлы в `data`.
3. Перезапустите сервер Odoo в PyCharm.
4. В браузере: **Apps** $\rightarrow$ **Update Apps List** $\rightarrow$ уберите синий фильтр `Apps` $\rightarrow$ найдите модуль >  **Install** (или **Upgrade**, если уже установлен).
5. Если нужно проверить БД: откройте **pgAdmin** $\rightarrow$ `Databases` $\rightarrow$ ваша БД $\rightarrow$ `Schemas` > `public` > `Tables` $\rightarrow$ ПКМ `Refresh`. Внутри таблицы `academia_alumno` в папке `Constraints` должен быть Foreign Key на `curso_id`.

### **Чек-лист «Если вылезла ошибка»**

• `Field "X" does not exist` — имя поля в XML не совпадает с именем поля в Python.
• `No matching record found for external id 'model_...'` — опечатка в `ir.model.access.csv` или забыли импортировать файл модели в `models/__init__.py`.
• Модуль не виден в списке Apps — проверьте `addons_path` в `odoo.conf` и наличие `__init__.py` в корне модуля.

---

Чтобы добавить новые связанные модели в уже существующий модуль `academia`, нужно выполнить 4 шага: создать файлы моделей, импортировать их, выдать права доступа и обновить модуль.

### 1. Создайте файлы моделей в папке `models/`

**Файл `models/departamento.py` (сторона «Один» — `One2many`):**

```python
from odoo import models, fields

class Departamento(models.Model):
    _name = 'academia.departamento'
    _description = 'Departamento'
    _rec_name = 'nombre'  # Обязательно, если главное поле называется 'nombre', а не 'name'

    nombre = fields.Char(string='Nombre', required=True)
    codigo = fields.Char(string='Código', required=True)

    # Связь One2many: ('целевая.модель', 'имя_поля_many2one_в_ней')
    asignatura_ids = fields.One2many(
        'academia.asignatura',
        'departamento_id',
        string='Asignaturas'
    )
```

Файл `models/asignatura.py` (сторона «Много» — `Many2one`):

```python
from odoo import models, fields

class Asignatura(models.Model):
    _name = 'academia.asignatura'
    _description = 'Asignatura'
    _rec_name = 'nombre'

    nombre = fields.Char(string='Nombre', required=True)
    codigo = fields.Char(string='Código', required=True)

    # Связь Many2one: создает Foreign Key в таблице PostgreSQL
    departamento_id = fields.Many2one(
        'academia.departamento',
        string='Departamento'
    )
```

### 2. Зарегистрируйте файлы в `models/__init__.py`

Откройте `models/__init__.py` и добавьте новые файлы к уже существующим импортам:

```python
from . import alumno, curso, profesor, aula
from . import departamento, asignatura
```

### 3. Добавьте права доступа в `security/ir.model.access.csv`

Без этих строк Odoo выдаст предупреждение в логах и скроет модели от пользователей. Допишите в конец файла:

```python
access_academia_departamento,access.academia.departamento,model_academia_departamento,,1,1,1,1
access_academia_asignatura,access.academia.asignatura,model_academia_asignatura,,1,1,1,1
```

## **4. Примените изменения**

1. Перезапустите сервер Odoo в PyCharm (Стоп $\rightarrow$ Play).
2. В браузере перейдите в **Apps** $\rightarrow$ найдите **Academia** $\rightarrow$ нажмите **Upgrade**.
3. Проверьте в **pgAdmin** (`Tables` $\rightarrow$ `Refresh`): должны появиться таблицы `academia_departamento` и `academia_asignatura` (с ключом `departamento_id` в `Constraints`).

---

Вот готовый шаблон решения экзаменационного задания на примере модуля **`biblioteca`** (две связанные модели: **Автор** и **Книга**)

### Шаг 1. Генерация каркаса в терминале

Выполните из папки `/opt/odoo17/odoo`:

```python
./odoo-bin scaffold biblioteca custom_addons/
```

### Шаг 2. Модели и связи (`biblioteca/models/models.py`)

Удалите шаблонный код и вставьте оба класса в один файл (импорты в `models/__init__.py` уже прописаны автоматически):

```python
from odoo import models, fields

class Autor(models.Model):
    _name = 'biblioteca.autor'
    _description = 'Autor'
    _rec_name = 'nombre'

    nombre = fields.Char(string='Nombre', required=True)
    codigo = fields.Char(string='Código', required=True)

    # Связь One2many: Один автор -> Много книг
    libro_ids = fields.One2many('biblioteca.libro', 'autor_id', string='Libros')

class Libro(models.Model):
    _name = 'biblioteca.libro'
    _description = 'Libro'
    _rec_name = 'nombre'

    nombre = fields.Char(string='Nombre', required=True)
    codigo = fields.Char(string='Código', required=True)

    # Связь Many2one: Много книг -> Один автор (создает Foreign Key в БД)
    autor_id = fields.Many2one('biblioteca.autor', string='Autor', ondelete='set null')
```

### Шаг 3. Права доступа (`biblioteca/security/ir.model.access.csv`)

Замените содержимое файла на эти 3 строки:

```python
id,name,model_id:id,group_id:id,perm_read,perm_write,perm_create,perm_unlink
access_biblioteca_autor,access.biblioteca.autor,model_biblioteca_autor,,1,1,1,1
access_biblioteca_libro,access.biblioteca.libro,model_biblioteca_libro,,1,1,1,1
```

### Шаг 4. Интерфейс и меню (`biblioteca/views/views.xml`)

Замените содержимое файла:

```python
<?xml version="1.0" encoding="utf-8"?>
<odoo>
    <!-- === АВТОРЫ === -->
    <record id="view_autor_tree" model="ir.ui.view">
        <field name="name">biblioteca.autor.tree</field>
        <field name="model">biblioteca.autor</field>
        <field name="arch" type="xml">
            <tree>
                <field name="nombre"/>
                <field name="codigo"/>
            </tree>
        </field>
    </record>

    <record id="view_autor_form" model="ir.ui.view">
        <field name="name">biblioteca.autor.form</field>
        <field name="model">biblioteca.autor</field>
        <field name="arch" type="xml">
            <form>
                <sheet>
                    <group>
                        <field name="nombre"/>
                        <field name="codigo"/>
                    </group>
                    <notebook>
                        <page string="Libros">
                            <field name="libro_ids"/>
                        </page>
                    </notebook>
                </sheet>
            </form>
        </field>
    </record>

    <record id="action_biblioteca_autor" model="ir.actions.act_window">
        <field name="name">Autores</field>
        <field name="res_model">biblioteca.autor</field>
        <field name="view_mode">tree,form</field>
    </record>

    <!-- === КНИГИ === -->
    <record id="view_libro_tree" model="ir.ui.view">
        <field name="name">biblioteca.libro.tree</field>
        <field name="model">biblioteca.libro</field>
        <field name="arch" type="xml">
            <tree>
                <field name="nombre"/>
                <field name="codigo"/>
                <field name="autor_id"/>
            </tree>
        </field>
    </record>

    <record id="view_libro_form" model="ir.ui.view">
        <field name="name">biblioteca.libro.form</field>
        <field name="model">biblioteca.libro</field>
        <field name="arch" type="xml">
            <form>
                <sheet>
                    <group>
                        <field name="nombre"/>
                        <field name="codigo"/>
                        <field name="autor_id"/>
                    </group>
                </sheet>
            </form>
        </field>
    </record>

    <record id="action_biblioteca_libro" model="ir.actions.act_window">
        <field name="name">Libros</field>
        <field name="res_model">biblioteca.libro</field>
        <field name="view_mode">tree,form</field>
    </record>

    <!-- === МЕНЮ === -->
    <menuitem id="menu_biblioteca_root" name="Biblioteca" sequence="10"/>
    <menuitem id="menu_biblioteca_autor" name="Autores" parent="menu_biblioteca_root" action="action_biblioteca_autor" sequence="10"/>
    <menuitem id="menu_biblioteca_libro" name="Libros" parent="menu_biblioteca_root" action="action_biblioteca_libro" sequence="20"/>
</odoo>
```

### Шаг 5. Манифест (`biblioteca/__manifest__.py`)

Раскомментируйте `security/ir.model.access.csv` и добавьте `'application': True`:

```python
{
    'name': "Biblioteca",
    'version': '1.0',
    'depends': ['base'],
    'data': [
        'security/ir.model.access.csv',
        'views/views.xml',
    ],
    'installable': True,
    'application': True,
}
```

## **Шаг 6. Запуск и проверка**

1. Перезапустите сервер Odoo в PyCharm.
2. В браузере: **Apps** $\rightarrow$ **Update Apps List** $\rightarrow$ уберите фильтр `Apps` $\rightarrow$ найдите **Biblioteca** $\rightarrow$ нажмите **Install**.
3. В **pgAdmin** (`Tables` $\rightarrow$ `Refresh`) появятся таблицы `biblioteca_autor` и `biblioteca_libro` с внешним ключом `autor_id` в `Constraints`.

---

Модуль **`festival_cine`** состоит из 3 связанных моделей (`festival.pelicula`, `festival.sala`, `festival.profesional`), 4 XML-файлов и файла прав доступа. Ниже — полная пошаговая инструкция с кодом под вашу структуру `/opt/odoo17/odoo/custom_addons/`.

## Шаг 1. Создайте структуру папок и файлов

Внутри `/opt/odoo17/odoo/custom_addons/` создайте папку `festival_cine` строго по дереву из задания (можно вручную в PyCharm — это быстрее, чем чистить лишние папки после `scaffold`):

```python
cd /opt/odoo17/odoo
/opt/odoo17/.venv/bin/python ./odoo-bin scaffold festival_cine custom_addons/
```

После этого `scaffold` создаст базовый каркас, но в нём будут лишние файлы и папки. Чтобы привести структуру к точному виду из практической работы, сделайте 3 быстрых правки:

1. **Удалите лишнее:** папки `controllers/` и `demo/`, а также файлы `models/models.py`, `views/views.xml` и `views/templates.xml`.
2. **Создайте нужные файлы:**
    - в `models/`: `sala.py`, `profesional.py`, `pelicula.py`
    - в `views/`: `pelicula_views.xml`, `sala_views.xml`, `profesional_views.xml`, `menu.xml`
3. **Поправьте `__init__.py` в корне `festival_cine/`:** оставьте только `from . import models` (уберите `from . import controllers`, иначе Odoo выдаст ошибку импорта).

```python
festival_cine/
├── __init__.py
├── __manifest__.py
├── models/
│   ├── __init__.py
│   ├── pelicula.py
│   ├── sala.py
│   └── profesional.py
├── views/
│   ├── pelicula_views.xml
│   ├── sala_views.xml
│   ├── profesional_views.xml
│   └── menu.xml
└── security/
    └── ir.model.access.csv
```

Корневой `festival_cine/__init__.py`:

```python
from . import models
```

`festival_cine/models/__init__.py`:

```python
from . import sala
from . import profesional
from . import pelicula
```

**`festival_cine/__manifest__.py`:**
*(Укажите своё имя в поле `author`. Порядок в `data` критичен: `ir.model.access.csv` идет первым, а `menu.xml` — последним, так как он ссылается на `action` из файлов представлений.)*

```python
{
    'name': 'Festival de Cine',
    'version': '1.0',
    'summary': 'Gestión de películas, salas y profesionales de un festival de cine',
    'description': 'Módulo personalizado para administrar películas participantes, salas de proyección y profesionales.',
    'author': 'Ваше Имя',
    'category': 'Entertainment',
    'depends': ['base'],
    'data': [
        'security/ir.model.access.csv',
        'views/pelicula_views.xml',
        'views/sala_views.xml',
        'views/profesional_views.xml',
        'views/menu.xml',
    ],
    'installable': True,
    'application': True,
    'license': 'LGPL-3',
}
```

## Шаг 2. Напишите три модели и связи (Python)

Обратите внимание на две ключевые детали из задания:

- Уникальность кодов (`Código` в фильмах и `Código de sala` в залах) задается через `_sql_constraints`.
- Для связи **Many2many** между фильмами и профессионалами мы явно указываем общую промежуточную таблицу `festival_pelicula_profesional_rel` в обеих моделях — так связь гарантированно будет работать в обе стороны.

**1. `models/sala.py` (`festival.sala`):**

```python
from odoo import models, fields

class FestivalSala(models.Model):
    _name = 'festival.sala'
    _description = 'Sala de proyección'
    _rec_name = 'nombre'

    nombre = fields.Char(string='Nombre', required=True)
    codigo = fields.Char(string='Código de sala', required=True, copy=False)
    capacidad = fields.Integer(string='Capacidad')
    planta = fields.Integer(string='Planta')
    tipo_pantalla = fields.Selection([
        ('estandar', 'Estándar'),
        ('imax', 'IMAX'),
        ('3d', '3D'),
    ], string='Tipo de pantalla')
    accesible = fields.Boolean(string='Accesible', default=True)
    disponible = fields.Boolean(string='Disponible', default=True)
    observaciones = fields.Text(string='Observaciones')

    # Relación One2many: una sala tiene cero o varias películas
    pelicula_ids = fields.One2many(
        'festival.pelicula',
        'sala_id',
        string='Películas asignadas'
    )

    _sql_constraints = [
        ('codigo_sala_unique', 'UNIQUE(codigo)', 'El código de sala debe ser único.')
    ]
```

2. `models/profesional.py` (`festival.profesional`):

```python
from odoo import models, fields

class FestivalProfesional(models.Model):
    _name = 'festival.profesional'
    _description = 'Profesional del cine'
    _rec_name = 'nombre_completo'

    nombre_completo = fields.Char(string='Nombre completo', required=True)
    documento = fields.Char(string='Documento identificativo', required=True)
    email = fields.Char(string='Correo electrónico')
    telefono = fields.Char(string='Teléfono')
    fecha_nacimiento = fields.Date(string='Fecha de nacimiento')
    nacionalidad = fields.Char(string='Nacionalidad')
    especialidad = fields.Selection([
        ('direccion', 'Dirección'),
        ('interpretacion', 'Interpretación'),
        ('guion', 'Guion'),
        ('produccion', 'Producción'),
        ('fotografia', 'Fotografía'),
    ], string='Especialidad')
    cache = fields.Float(string='Caché', digits=(16, 2))
    activo = fields.Boolean(string='Activo', default=True)
    biografia = fields.Text(string='Biografía')

    # Relación Many2many con películas (misma tabla intermedia, columnas invertidas)
    pelicula_ids = fields.Many2many(
        'festival.pelicula',
        'festival_pelicula_profesional_rel',
        'profesional_id',
        'pelicula_id',
        string='Películas'
    )
```

3. `models/pelicula.py` (`festival.pelicula`):

```python
from odoo import models, fields

class FestivalPelicula(models.Model):
    _name = 'festival.pelicula'
    _description = 'Película del festival'
    _rec_name = 'titulo'

    titulo = fields.Char(string='Título', required=True)
    codigo = fields.Char(string='Código', required=True, copy=False)
    sinopsis = fields.Text(string='Sinopsis')
    duracion = fields.Integer(string='Duración (minutos)')
    fecha_estreno = fields.Date(string='Fecha de estreno')
    presupuesto = fields.Float(string='Presupuesto', digits=(16, 2))
    genero = fields.Selection([
        ('drama', 'Drama'),
        ('comedia', 'Comedia'),
        ('accion', 'Acción'),
        ('documental', 'Documental'),
        ('animacion', 'Animación'),
    ], string='Género')
    clasificacion = fields.Selection([
        ('tp', 'Todos los públicos'),
        ('7', '+7'),
        ('12', '+12'),
        ('16', '+16'),
        ('18', '+18'),
    ], string='Clasificación')
    presentada = fields.Boolean(string='Presentada', default=True)
    fecha_inscripcion = fields.Date(
        string='Fecha de inscripción',
        default=fields.Date.context_today
    )

    # Relación Many2one obligatoria: cada película pertenece a una sala
    sala_id = fields.Many2one(
        'festival.sala',
        string='Sala',
        required=True
    )

    # Relación Many2many con profesionales mediante tabla intermedia
    profesional_ids = fields.Many2many(
        'festival.profesional',
        'festival_pelicula_profesional_rel',
        'pelicula_id',
        'profesional_id',
        string='Profesionales'
    )

    _sql_constraints = [
        ('codigo_pelicula_unique', 'UNIQUE(codigo)', 'El código de la película debe ser único.')
    ]
```

## Шаг 3. Настройте права доступа (`security/ir.model.access.csv`)

По условию задания права выдаются группе `base.group_user`, при этом **удалять (`perm_unlink`) можно только фильмы**, а залы и профессионалов — нельзя (`0`).

```python
id,name,model_id:id,group_id:id,perm_read,perm_write,perm_create,perm_unlink
access_festival_pelicula,access.festival.pelicula,model_festival_pelicula,base.group_user,1,1,1,1
access_festival_sala,access.festival.sala,model_festival_sala,base.group_user,1,1,1,0
access_festival_profesional,access.festival.profesional,model_festival_profesional,base.group_user,1,1,1,0
```

## Шаг 4. Создайте представления (XML) и меню

**1. `views/pelicula_views.xml`:**

```python
<?xml version="1.0" encoding="utf-8"?>
<odoo>
    <record id="view_festival_pelicula_tree" model="ir.ui.view">
        <field name="name">festival.pelicula.tree</field>
        <field name="model">festival.pelicula</field>
        <field name="arch" type="xml">
            <tree>
                <field name="titulo"/>
                <field name="codigo"/>
                <field name="genero"/>
                <field name="duracion"/>
                <field name="fecha_estreno"/>
                <field name="sala_id"/>
            </tree>
        </field>
    </record>

    <record id="view_festival_pelicula_form" model="ir.ui.view">
        <field name="name">festival.pelicula.form</field>
        <field name="model">festival.pelicula</field>
        <field name="arch" type="xml">
            <form>
                <sheet>
                    <group>
                        <group>
                            <field name="titulo"/>
                            <field name="codigo"/>
                            <field name="genero"/>
                            <field name="clasificacion"/>
                            <field name="sala_id"/>
                        </group>
                        <group>
                            <field name="duracion"/>
                            <field name="fecha_estreno"/>
                            <field name="presupuesto"/>
                            <field name="presentada"/>
                            <field name="fecha_inscripcion"/>
                        </group>
                    </group>
                    <notebook>
                        <page string="Sinopsis">
                            <field name="sinopsis"/>
                        </page>
                        <page string="Profesionales">
                            <field name="profesional_ids"/>
                        </page>
                    </notebook>
                </sheet>
            </form>
        </field>
    </record>

    <record id="action_festival_pelicula" model="ir.actions.act_window">
        <field name="name">Películas</field>
        <field name="res_model">festival.pelicula</field>
        <field name="view_mode">tree,form</field>
    </record>
</odoo>
```

2. `views/sala_views.xml`:

```python
<?xml version="1.0" encoding="utf-8"?>
<odoo>
    <record id="view_festival_sala_tree" model="ir.ui.view">
        <field name="name">festival.sala.tree</field>
        <field name="model">festival.sala</field>
        <field name="arch" type="xml">
            <tree>
                <field name="nombre"/>
                <field name="codigo"/>
                <field name="capacidad"/>
                <field name="tipo_pantalla"/>
                <field name="disponible"/>
            </tree>
        </field>
    </record>

    <record id="view_festival_sala_form" model="ir.ui.view">
        <field name="name">festival.sala.form</field>
        <field name="model">festival.sala</field>
        <field name="arch" type="xml">
            <form>
                <sheet>
                    <group>
                        <group>
                            <field name="nombre"/>
                            <field name="codigo"/>
                            <field name="capacidad"/>
                            <field name="planta"/>
                        </group>
                        <group>
                            <field name="tipo_pantalla"/>
                            <field name="accesible"/>
                            <field name="disponible"/>
                        </group>
                    </group>
                    <notebook>
                        <page string="Películas asignadas">
                            <field name="pelicula_ids"/>
                        </page>
                        <page string="Observaciones">
                            <field name="observaciones"/>
                        </page>
                    </notebook>
                </sheet>
            </form>
        </field>
    </record>

    <record id="action_festival_sala" model="ir.actions.act_window">
        <field name="name">Salas de proyección</field>
        <field name="res_model">festival.sala</field>
        <field name="view_mode">tree,form</field>
    </record>
</odoo>
```

3. `views/profesional_views.xml`:

```python
<?xml version="1.0" encoding="utf-8"?>
<odoo>
    <record id="view_festival_profesional_tree" model="ir.ui.view">
        <field name="name">festival.profesional.tree</field>
        <field name="model">festival.profesional</field>
        <field name="arch" type="xml">
            <tree>
                <field name="nombre_completo"/>
                <field name="documento"/>
                <field name="especialidad"/>
                <field name="email"/>
                <field name="activo"/>
            </tree>
        </field>
    </record>

    <record id="view_festival_profesional_form" model="ir.ui.view">
        <field name="name">festival.profesional.form</field>
        <field name="model">festival.profesional</field>
        <field name="arch" type="xml">
            <form>
                <sheet>
                    <group>
                        <group>
                            <field name="nombre_completo"/>
                            <field name="documento"/>
                            <field name="especialidad"/>
                            <field name="cache"/>
                            <field name="activo"/>
                        </group>
                        <group>
                            <field name="email"/>
                            <field name="telefono"/>
                            <field name="fecha_nacimiento"/>
                            <field name="nacionalidad"/>
                        </group>
                    </group>
                    <notebook>
                        <page string="Películas asociadas">
                            <field name="pelicula_ids"/>
                        </page>
                        <page string="Biografía">
                            <field name="biografia"/>
                        </page>
                    </notebook>
                </sheet>
            </form>
        </field>
    </record>

    <record id="action_festival_profesional" model="ir.actions.act_window">
        <field name="name">Profesionales</field>
        <field name="res_model">festival.profesional</field>
        <field name="view_mode">tree,form</field>
    </record>
</odoo>
```

4. `views/menu.xml`:

```python
<?xml version="1.0" encoding="utf-8"?>
<odoo>
    <menuitem id="menu_festival_root"
              name="Festival de Cine"
              sequence="10"/>

    <menuitem id="menu_festival_peliculas"
              name="Gestión de películas"
              parent="menu_festival_root"
              action="action_festival_pelicula"
              sequence="10"/>

    <menuitem id="menu_festival_profesionales"
              name="Gestión de profesionales"
              parent="menu_festival_root"
              action="action_festival_profesional"
              sequence="20"/>

    <menuitem id="menu_festival_configuracion"
              name="Configuración"
              parent="menu_festival_root"
              sequence="30"/>

    <menuitem id="menu_festival_salas"
              name="Salas de proyección"
              parent="menu_festival_configuracion"
              action="action_festival_sala"
              sequence="10"/>
</odoo>
```

## Шаг 5. Установка, тестирование и сборка для сдачи

1. **Перезапустите Odoo** в PyCharm (Стоп $\rightarrow$ Play).
2. В браузере: **Apps** $\rightarrow$ **Update Apps List** $\rightarrow$ снимите фильтр `Apps` $\rightarrow$ найдите **Festival de Cine** $\rightarrow$ нажмите **Install**.
3. **Заполните тестовые данные** строго в таком порядке (потому что у фильма поле `sala_id` обязательное):
    - Создайте **3 зала** (через *Configuración $\rightarrow$ Salas de proyección*).
    - Создайте **4 профессионалов** (*Gestión de profesionales*).
    - Создайте **5 фильмов** (*Gestión de películas*), привязав каждый к залу.
    - Привяжите **2 профессионалов к 1 фильму**, а затем **1 профессионала к 2 разным фильмам**.
4. **Проверьте работу:**
    - Откройте карточку зала — во вкладке *Películas asignadas* должны отображаться фильмы этого зала.
    - Откройте карточку профессионала — во вкладке *Películas asociadas* должны быть его фильмы.
    - Проверьте права: попробуйте удалить зал или профессионала (кнопки «Удалить» в меню *Action* быть не должно), а для фильма — должна быть.
5. **Сделайте скриншоты для отчета:**
    - Главное меню с подменю (включая *Configuración $\rightarrow$ Salas de proyección*).
    - Списки (`tree`) всех трех моделей.
    - Формы (`form`) всех трех моделей с видимыми связями (вкладки с фильмами и профессионалами).
6. **Упакуйте архив `festival_cine.zip`:**
Убедитесь, что внутри архива нет лишней папки `__pycache__`. В терминале из `/opt/odoo17/odoo/custom_addons/` можно выполнить:

```python
zip -r festival_cine.zip festival_cine -x "*/__pycache__/*"
```

rec_name = 'nombre'
nombre = fields.Char(string="Nombre" requered=True)
'biblioteca_libro_genero_rel', 'genero_id', 'libro_id', 
prestamo ids one 2 many