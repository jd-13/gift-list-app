import { Person, PersonList } from "@/lib/database";
import { EditPersonModal } from "@/lib/editPersonModal";
import { useEffect, useState } from "react";
import {View, StyleSheet, TouchableOpacity, FlatList, Text } from "react-native";
import FontAwesome6 from "react-native-vector-icons/FontAwesome6";
import { getReadableDate } from "@/lib/utils";

function sortPersonsByDate(persons: Person[]) {
  // Sort persons by date (ignoring year), soonest first, null dates last
  // Dates that have already occurred this year should be moved to the end of the list
  const currentMonthDay: number = (new Date().getMonth() + 1) * 100 + new Date().getDate();

  persons.sort((a: Person, b: Person) => {
    if (a.date && b.date) {
      const aMonthDay = (a.date.getMonth() + 1) * 100 + a.date.getDate();
      const bMonthDay = (b.date.getMonth() + 1) * 100 + b.date.getDate();
      const aPast = aMonthDay < currentMonthDay;
      const bPast = bMonthDay < currentMonthDay;

      if (aPast && !bPast) {
        return 1;
      } else if (!aPast && bPast) {
        return -1;
      } else {
        return aMonthDay - bMonthDay;
      }
    } else if (a.date) {
      return -1;
    } else if (b.date) {
      return 1;
    } else {
      return 0;
    }
  });

  return persons;
}

export default function Index() {
  const [modalVisible, setModalVisible] = useState(false);
  const [editingPerson, setEditingPerson] = useState<Person>(new Person());
  const [persons, setPersons] = useState<Person[]>([]);

  const [personList] = useState(new PersonList());

  useEffect(() => {
    // Load saved data on mount
    personList.loadFromStorage().then(() => {
      setPersons(sortPersonsByDate(personList.getAll()));
    });
  }, []);


  const openAddModal = () => {
    setEditingPerson(new Person());
    setModalVisible(true);
  };

  const openEditModal = (person: Person) => {
    setEditingPerson(person);
    setModalVisible(true);
  };

  const submitEdit = (person: Person) => {
    personList.upsertPerson(person);
    setModalVisible(false);
    setPersons(sortPersonsByDate(personList.getAll()));
    personList.saveToStorage();
  };

  const onDelete = (uuid: string) => {
    personList.deletePerson(uuid);
    setPersons(sortPersonsByDate(personList.getAll()));
    personList.saveToStorage();
  };

  return (
    <View style={styles.container}>
      <TouchableOpacity style={styles.fab} onPress={() => openAddModal()}>
        <FontAwesome6 name="plus" size={24} color="white"/>
      </TouchableOpacity>

      <FlatList
        data={persons}
        keyExtractor={(item) => item.uuid}
        renderItem={({ item }) => (
          <View style={{flexDirection: 'row', alignItems: 'center'}}>
            <TouchableOpacity style={styles.personItem} onPress={() => openEditModal(item)}>
              <Text style={styles.personName}>{item.name || "No name set"}</Text>
              <Text style={styles.personDate}>{item.date ? getReadableDate(item.date, item.useYear) : "No birthday set"}</Text>
            </TouchableOpacity>
            <TouchableOpacity style={styles.deleteButton} onPress={() => onDelete(item.uuid)}>
              <FontAwesome6 name="trash" size={24} color="grey"/>
            </TouchableOpacity>
          </View>
        )}
      />

      <EditPersonModal visible={modalVisible} onClose={() => setModalVisible(false)} editingPerson={editingPerson} onSubmit={(person) => submitEdit(person)}/>
    </View>
  );
}

const styles = StyleSheet.create({
  container: {
    flex: 1,
    justifyContent: 'center',
    alignItems: 'center',
  },
  fab: {
    position: 'absolute',
    bottom: 30,
    right: 30,
    backgroundColor: '#6200ee', // Material purple
    width: 60,
    height: 60,
    borderRadius: 30,
    justifyContent: 'center',
    alignItems: 'center',
    elevation: 5, // Android shadow
    shadowColor: '#000', // iOS shadow
    shadowOffset: { width: 0, height: 2 },
    shadowOpacity: 0.3,
    shadowRadius: 3,
  },
  personItem: {
    padding: 15,
    borderBottomWidth: 1,
    borderColor: '#eee',
  },
  personName: {
    fontSize: 16,
  },
  personDate: {
    fontSize: 12,
    color: '#666',
  },
  deleteButton: {
    justifyContent: 'center',
    alignItems: 'center',
    width: 80,
  },
});
