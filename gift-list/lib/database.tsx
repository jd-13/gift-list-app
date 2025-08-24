import uuid from "react-native-uuid";

export class Person {
  uuid: string = uuid.v4().toString();
  name: string = "";
  date: Date | null = null;

  constructor() {}
}

export class PersonList {
  private people: Person[] = [];

  upsertPerson(person: Person) {
    const index = this.people.findIndex(p => p.uuid === person.uuid);
    if (index >= 0) {
      this.people[index] = person;
    } else {
      this.people.push(person);
    }
  }

  getAll() {
    return this.people;
  }
}
