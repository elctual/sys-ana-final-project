
CREATE DATABASE IF NOT EXISTS moviecritics;
USE moviecritics;

CREATE TABLE IF NOT EXISTS Person (
    PersonID    INT PRIMARY KEY AUTO_INCREMENT,
    FirstName   VARCHAR(100) NOT NULL,
    LastName    VARCHAR(100) NOT NULL,
    DateOfBirth DATE,
    Nationality VARCHAR(100)
);

CREATE TABLE IF NOT EXISTS `User` (
    UserId   INT PRIMARY KEY AUTO_INCREMENT,
    Username VARCHAR(100) NOT NULL UNIQUE,
    Password VARCHAR(100) NOT NULL,
    UserType INT NOT NULL COMMENT '1 = Parent/Adult, 2 = Child',
    Email    VARCHAR(255)
);

CREATE TABLE IF NOT EXISTS Movies (
    MovieID            INT PRIMARY KEY AUTO_INCREMENT,
    Title              VARCHAR(255) NOT NULL,
    ReleaseDate        DATE,
    Language           VARCHAR(100),
    CountryOfOrigin    VARCHAR(100),
    Genre              VARCHAR(100),
    DirectorId         INT,
    IsWatched          BOOLEAN DEFAULT FALSE,
    LeadingActorId     INT,
    SupportingActorId  INT,
    Rating             INT DEFAULT 0,
    About              TEXT,
    Comments           TEXT,
    Poster             VARCHAR(255),
    ParentalRestriction BOOLEAN DEFAULT FALSE,
    FOREIGN KEY (DirectorId)        REFERENCES Person(PersonID) ON DELETE SET NULL,
    FOREIGN KEY (LeadingActorId)    REFERENCES Person(PersonID) ON DELETE SET NULL,
    FOREIGN KEY (SupportingActorId) REFERENCES Person(PersonID) ON DELETE SET NULL
);

CREATE TABLE IF NOT EXISTS Watchlist (
    WatchlistId INT PRIMARY KEY AUTO_INCREMENT,
    UserId      INT NOT NULL,
    MovieId     INT NOT NULL,
    AddedDate   DATETIME DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (UserId)  REFERENCES `User`(UserId)  ON DELETE CASCADE,
    FOREIGN KEY (MovieId) REFERENCES Movies(MovieID) ON DELETE CASCADE
);

INSERT INTO Person (FirstName, LastName, DateOfBirth, Nationality) VALUES
('Christopher', 'Nolan',    '1970-07-30', 'British'),
('Quentin',     'Tarantino','1963-03-27', 'American'),
('Steven',      'Spielberg','1946-12-18', 'American'),
('Ridley',      'Scott',    '1937-11-30', 'British'),
('Denis',       'Villeneuve','1967-10-03','Canadian'),
('Leonardo',    'DiCaprio', '1974-11-11', 'American'),
('Scarlett',    'Johansson','1984-11-22', 'American'),
('Tom',         'Hanks',    '1956-07-09', 'American'),
('Cillian',     'Murphy',   '1976-05-25', 'Irish'),
('Zendaya',     'Coleman',  '1996-09-01', 'American'),
('Brad',        'Pitt',     '1963-12-18', 'American'),
('Margot',      'Robbie',   '1990-07-02', 'Australian'),
('Robert',      'Downey',   '1965-04-04', 'American'),
('Timothee',    'Chalamet', '1995-12-27', 'American'),
('Jennifer',    'Lawrence', '1990-08-15', 'American');

INSERT INTO `User` (Username, Password, UserType, Email) VALUES
('parent1',   'pass123', 1, 'parent1@family.com'),
('parent2',   'pass456', 1, 'parent2@family.com'),
('child1',    'child111',2, 'child1@family.com'),
('child2',    'child222',2, 'child2@family.com'),
('child3',    'child333',2, 'child3@family.com');

INSERT INTO Movies (Title, ReleaseDate, Language, CountryOfOrigin, Genre, DirectorId, IsWatched, LeadingActorId, SupportingActorId, Rating, About, Comments, Poster, ParentalRestriction) VALUES
('Inception',        '2010-07-16','English','USA','Sci-Fi',  1, TRUE,  6,  9,  9, 'A thief who steals corporate secrets through dream-sharing technology.',       'Mind-blowing!',         '', FALSE),
('Pulp Fiction',     '1994-10-14','English','USA','Thriller',2, TRUE,  11, 12, 9, 'Various interconnected stories of criminals in Los Angeles.',                  'Classic masterpiece.',  '', TRUE),
('Schindler''s List','1993-11-30','English','USA','Drama',   3, FALSE, 8,  7,  10,'The story of Oskar Schindler who saved over a thousand Jewish lives.',         NULL,                    '', FALSE),
('Gladiator',        '2000-05-05','English','USA','Action',  4, TRUE,  13, 11, 8, 'A former Roman general seeks revenge against the emperor who murdered his family.','Great action film.','', TRUE),
('Dune',             '2021-10-22','English','USA','Sci-Fi',  5, FALSE, 14, 10, 9, 'A noble family becomes embroiled in a war for the desert planet Arrakis.',     NULL,                    '', FALSE),
('Oppenheimer',      '2023-07-21','English','USA','Drama',   1, TRUE,  9,  6,  9, 'The story of J. Robert Oppenheimer and the Manhattan Project.',                'Oscar worthy!',         '', FALSE),
('The Lion King',    '1994-06-24','English','USA','Animation',3,TRUE,  7,  8,  8, 'Lion prince Simba flees his kingdom only to learn the true meaning of responsibility.','Kids love it!', '', FALSE),
('Toy Story',        '1995-11-22','English','USA','Animation',3,TRUE,  8,  7,  8, 'A cowboy doll is profoundly threatened when a new spaceman toy arrives.',      'Family classic.',       '', FALSE);

INSERT INTO Watchlist (UserId, MovieId, AddedDate) VALUES
(3, 5, CURRENT_DATE),
(3, 7, CURRENT_DATE),
(4, 1, CURRENT_DATE),
(4, 8, CURRENT_DATE),
(5, 3, CURRENT_DATE);

#moviecritics tests
SELECT * FROM movies;
SELECT * FROM person;
SELECT * FROM user;
DROP TABLE movies;
DROP TABLE person;
DROP TABLE user;
DESCRIBE Watchlist;
SELECT * FROM Watchlist;
SELECT * FROM Watchlist w JOIN Movies m ON w.MovieId = m.MovieID WHERE w.UserId = 3;