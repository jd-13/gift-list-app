import { Person, PersonList } from "@/lib/database";
import { EditPersonModal } from "@/lib/editPersonModal";
import { useEffect, useState } from "react";
import {View, StyleSheet, TouchableOpacity, FlatList, Text } from "react-native";
import FontAwesome6 from "react-native-vector-icons/FontAwesome6";
import { getReadableDate } from "@/lib/utils";

export default function Index() {
  const [modalVisible, setModalVisible] = useState(false);
  const [editingPerson, setEditingPerson] = useState<Person>(new Person());
  const [persons, setPersons] = useState<Person[]>([]);

  const [personList] = useState(new PersonList());

  useEffect(() => {
    // Load saved data on mount
    personList.loadFromStorage().then(() => {
      setPersons(personList.getAll());
    });
  }, []);

  useEffect(() => {
    setPersons(personList.getAll());
  }, [personList]);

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
    personList.saveToStorage();
  };

  const onDelete = (uuid: string) => {
    personList.deletePerson(uuid);
    setPersons(personList.getAll());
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
          <View style={{flexDirection: 'row', alignItems: 'center', justifyContent: 'space-around', width: '100%'}}>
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
