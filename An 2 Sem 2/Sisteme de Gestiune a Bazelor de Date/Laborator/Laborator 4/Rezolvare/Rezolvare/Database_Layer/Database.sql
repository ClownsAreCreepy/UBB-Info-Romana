CREATE DATABASE Filme
USE Filme

CREATE TABLE Directors (
	id INT IDENTITY(1,1) PRIMARY KEY,
	nume NVARCHAR(100) NOT NULL
)

CREATE TABLE Movies (
	id INT IDENTITY(1,1) PRIMARY KEY,
	title NVARCHAR(200) NOT NULL,
	release_year INT,
	id_director INT FOREIGN KEY REFERENCES Directors(id)
)

CREATE TABLE Actors (
	id INT PRIMARY KEY IDENTITY(1,1),
	nume NVARCHAR(100) NOT NULL
)

CREATE TABLE MovieActor (
	id_movie INT FOREIGN KEY REFERENCES Movies(id),
	id_actor INT FOREIGN KEY REFERENCES Actors(id),

	CONSTRAINT pk_MovieActor PRIMARY KEY (id_movie, id_actor)
)

-- Insert data
INSERT INTO Directors (nume) VALUES
('Christopher Nolan'),
('Greta Gerwig'),
('Martin Scorsese')

INSERT INTO Movies (title, release_year, id_director) VALUES
('Inception', 2010, 1),
('Interstellar', 2014, 1),
('Barbie', 2023, 2),
('Ladybird', 2017, 2),
('Little Women', 2019, 2),
('The Wolf of Wall Street', 2013, 3),
('Goodfellas', 1990, 3),
('Taxi Driver', 1976, 3),
('The Irishman', 2019, 3)

INSERT INTO Actors (nume) VALUES
('Leonardo DiCaprio'),
('Margot Robbie'),
('Ryan Gosling'),
('Robert De Niro')

INSERT INTO MovieActor VALUES
(1, 1),
(3, 2),
(3, 3),
(6, 1),
(6, 2),
(7, 4)

-- Checking Movies
SELECT * FROM Movies

-- Deleting the extra movies
DELETE FROM Movies
WHERE title like 'Project %'

-- Deleting the extra directors
DELETE FROM Directors
WHERE nume like 'Director %'

-- Selects for the indexes
SELECT * FROM Movies WHERE title = 'Barbie'
SELECT * FROM Movies WHERE id_director = 2
SELECT * FROM Movies WHERE release_year BETWEEN 2000 AND 2010
SELECT * FROM Movies WHERE id_director = 2 AND release_year > 2000

-- Adding the indexes
CREATE NONCLUSTERED INDEX idx_movies_title ON Movies (title)
CREATE NONCLUSTERED INDEX idx_movies_id_director ON Movies (id_director)
CREATE NONCLUSTERED INDEX idx_movies_year ON Movies(release_year)
CREATE NONCLUSTERED INDEX idx_movies_director_year ON Movies(id_director, release_year)

-- Deleting the indexes
DROP INDEX idk_movies_title
DROP INDEX idx_movies_id_director
DROP INDEX idx_movies_id_director
DROP INDEX idx_movies_director_year