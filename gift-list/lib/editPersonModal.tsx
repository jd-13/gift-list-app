import { Modal, Platform, Switch, TextInput, TouchableOpacity } from "react-native";
import { View, Text, StyleSheet } from "react-native";
import { Person } from "./database";
import { useEffect, useState } from "react";
import DateTimePicker from '@react-native-community/datetimepicker';

type EditPersonModalProps = {
  visible: boolean;
  onClose: () => void;
  editingPerson: Person;
  onSubmit: (person: Person) => void;
};

export function EditPersonModal({ visible, onClose, editingPerson, onSubmit }: EditPersonModalProps) {
  const [name, setName] = useState("");
  const [birthday, setBirthday] = useState<Date | null>(null);
  const [useYear, setUseYear] = useState(false);
  const [showPicker, setShowPicker] = useState(false);

  useEffect(() => {
    // Populate name if editing an existing person
    if (editingPerson.name) {
      setName(editingPerson.name);
    } else {
      setName("");
    }

    if (editingPerson.date) {
      setBirthday(editingPerson.date);
    } else {
      setBirthday(null);
    }

    setUseYear(editingPerson.useYear);
  }, [editingPerson, visible]);

  const onDateChange = (event: any, selectedDate?: Date) => {
    setShowPicker(Platform.OS === 'ios'); // iOS keeps picker open

    if (selectedDate) {
      setBirthday(selectedDate);
    }
  };

  const handleSubmit = () => {
    editingPerson.name = name;

    if (birthday) {
      editingPerson.date = birthday;
    } else {
      editingPerson.date = null;
    }

    editingPerson.useYear = useYear;

    onSubmit(editingPerson);
  };

  return (
    <Modal
      visible={visible}
      transparent={true}
      animationType="fade"
      onRequestClose={onClose} // Android back button
    >
      <View style={styles.modalBackground}>
        <View style={styles.modalContent}>
          <Text style={styles.title}>
            {editingPerson?.name !== "" ? "Add Person" : "Edit Person"}
          </Text>

          <TextInput style={styles.input} placeholder="Enter name" value={name} onChangeText={setName}/>

          <TouchableOpacity style={styles.dateButton} onPress={() => setShowPicker(true)}>
            <Text style={styles.dateText}>
              {birthday ? `${birthday.getDate()} / ${birthday.getMonth() + 1} / ${birthday.getFullYear()}` : "Select Birthday"}
            </Text>
          </TouchableOpacity>

          {showPicker && (
            <DateTimePicker
              value={birthday || new Date(2000, 0, 1)}
              mode="date"
              display="spinner"
              onChange={onDateChange}
            />
          )}

          <View style={styles.switchRow}>
            <Text style={styles.switchLabel}>Include Year</Text>
            <Switch
              value={useYear}
              onValueChange={setUseYear}
              trackColor={{ false: '#ccc', true: '#6200ee' }}
              thumbColor={useYear ? '#fff' : '#fff'}
            />
          </View>

          <View style={styles.buttonRow}>
            <TouchableOpacity style={[styles.button, styles.cancelButton]} onPress={onClose}>
              <Text style={styles.buttonText}>Cancel</Text>
            </TouchableOpacity>

            <TouchableOpacity style={[styles.button, styles.saveButton]} onPress={handleSubmit}>
              <Text style={styles.buttonText}>Save</Text>
            </TouchableOpacity>
          </View>
        </View>
      </View>
    </Modal>
  );
}

const styles = StyleSheet.create({
  modalBackground: {
    flex: 1,
    justifyContent: 'center',
    alignItems: 'center',
    backgroundColor: 'rgba(0,0,0,0.5)',
  },
  modalContent: {
    width: 320,
    padding: 20,
    backgroundColor: 'white',
    borderRadius: 12,
    elevation: 5, // Android shadow
    shadowColor: '#000', // iOS shadow
    shadowOffset: { width: 0, height: 2 },
    shadowOpacity: 0.3,
    shadowRadius: 4,
  },
  title: {
    fontSize: 18,
    fontWeight: 'bold',
    marginBottom: 15,
    textAlign: 'center',
  },
  input: {
    borderWidth: 1,
    borderColor: '#ccc',
    borderRadius: 8,
    paddingVertical: 10,
    paddingHorizontal: 12,
    marginBottom: 20,
    fontSize: 16,
  },
  buttonRow: {
    flexDirection: 'row',
    justifyContent: 'space-between',
  },
  button: {
    flex: 1,
    paddingVertical: 12,
    borderRadius: 8,
    alignItems: 'center',
    marginHorizontal: 5,
  },
  cancelButton: {
    backgroundColor: '#ccc',
  },
  saveButton: {
    backgroundColor: '#6200ee',
  },
  buttonText: {
    color: 'white',
    fontWeight: 'bold',
  },
  dateButton: {
    padding: 10,
    borderWidth: 1,
    borderColor: '#ccc',
    borderRadius: 8,
    marginBottom: 20,
    alignItems: 'center'
  },
  dateText: {
    fontSize: 16
  },
  switchRow: {
    flexDirection: 'row',
    alignItems: 'center',
    justifyContent: 'space-between',
    marginBottom: 20
  },
  switchLabel: {
    fontSize: 16
  },
});