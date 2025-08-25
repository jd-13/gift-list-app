import uuid from "react-native-uuid";
import AsyncStorage from '@react-native-async-storage/async-storage';

export class Person {
  uuid: string = uuid.v4().toString();
  name: string = "";
  date: Date | null = null;
  useYear: boolean = false;
  giftIdeas: string = "";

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

  deletePerson(uuid: string) {
    this.people = this.people.filter(p => p.uuid !== uuid);
  }

  getAll() {
    return this.people.slice();
  }

  async saveToStorage() {
    try {
      const json = JSON.stringify(this.people);
      await AsyncStorage.setItem('@PersonList', json);
      console.log('PersonList saved!');
    } catch (e) {
      console.error('Failed to save PersonList:', e);
    }
  }

  async loadFromStorage() {
    try {
      const json = await AsyncStorage.getItem('@PersonList');
      if (json) {
        this.people = JSON.parse(json, (key, value) => {
          if (typeof value === "string" && /^\d{4}-\d{2}-\d{2}T/.test(value)) {
            return new Date(value);
          }
          return value;
        });
      }
    } catch (e) {
      console.error('Failed to load PersonList:', e);
    }
  }
}
