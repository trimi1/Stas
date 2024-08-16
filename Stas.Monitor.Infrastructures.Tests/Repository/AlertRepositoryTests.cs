using System.Data.Common;
using System.Data.SQLite;
using NSubstitute;
using Stas.Monitor.Domains.Models;
using Stas.Monitor.Infrastructures.Exceptions;
using Stas.Monitor.Infrastructures.Repositories;

namespace Stas.Monitor.Infrastructures.Tests.Repository;

public class AllRepositoryTests
{
    /*create table thermometers
(
    id   int auto_increment
        primary key,
    name varchar(40) not null,
    is_thermometer_active boolean not null,
    constraint thermometers_name_unique
        unique (name)
);

create table measurements
(
    id                int auto_increment
        primary key,
    measurement_type  varchar(40) not null,
    timestamp         datetime    not null,
    measurement_value varchar(10) not null,
    id_thermometer    int         not null,
    constraint measurements_thermometers_id_fk
        foreign key (id_thermometer) references thermometers (id)
            on update cascade on delete cascade
);

create table alerts
(
    id                   int auto_increment
        primary key,
    alert_type              varchar(40) not null,
    alert_message           varchar(100) not null,
    alert_duration          varchar(10)  not null,
    is_alert_finished       boolean      not null,
    start_alert_timestamp   datetime     not null,
    last_updated_timestamp  datetime     not null,

    id_measurement       int         not null,
    id_thermometer       int         not null,
    constraint alerts_measurement_id_fk
        foreign key (id_measurement) references measurements (id)
            on update cascade on delete cascade,
    constraint alerts_thermometer_id_fk
        foreign key (id_thermometer) references thermometers (id)
            on update cascade on delete cascade
);

create table command
(
    id                   int auto_increment
        primary key,
    probe_type            varchar(40) not null,
    is_increase           boolean      not null,
    date_command          datetime     not null,
    id_thermometer        int         not null,
    constraint command_thermometer_id_fk
        foreign key (id_thermometer) references thermometers (id)
            on update cascade on delete cascade
);*/
//A RECONVERTIR en sqlite
    private const string CreateTableThermometer = "CREATE TABLE  thermometers (" +
                                                  "

    private const string Path = "Data Source=DataBaseTester.sqlite;Version=3;";
}
