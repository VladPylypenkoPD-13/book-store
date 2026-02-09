import React, { Component } from 'react';
import { Container, Form, FormGroup, Label, Input, Button } from 'reactstrap';
import { Link } from 'react-router-dom';
import AppNavbar from './AppNavbar';

class EditExpense extends Component {

    constructor(props) {
        super(props);
        this.state = {
            amount: '',
            note: '',
            groupId: ''
        };
    }

    async componentDidMount() {
        const { id } = this.props.match.params;

        // Fetch expense details
        const expenseResponse = await fetch(`/expenses/${id}`);
        if (expenseResponse.ok) {
            const expense = await expenseResponse.json();
            this.setState({
                amount: expense.amount,
                note: expense.note,
                groupId: expense.groupId
            });
        } else {
            console.error('Failed to fetch expense details');
        }
    }

    handleChange = (event) => {
        const { name, value } = event.target;
        this.setState({ [name]: value });
    }

    handleSubmit = async (event) => {
        event.preventDefault();
        const { id } = this.props.match.params;

        const { amount, note, groupId } = this.state;
        const expense = {
            amount: parseFloat(amount),
            note
        };

        const response = await fetch(`/expenses/${id}`, {
            method: 'PUT',
            headers: {
                'Content-Type': 'application/json'
            },
            body: JSON.stringify(expense)
        });

        if (response.ok) {
            this.props.history.push(`/groupsOverview/${groupId}`);
        } else {
            console.error('Failed to update expense');
        }
    }

    render() {
        const { amount, note, groupId } = this.state;

        return (
            <div>
                <AppNavbar />
                <Container>
                    <h2>Редагувати витрату</h2>
                    <Form onSubmit={this.handleSubmit}>
                        <FormGroup>
                            <Label for="amount">Сума</Label>
                            <Input type="number" name="amount" id="amount" value={amount} onChange={this.handleChange} required />
                        </FormGroup>
                        <FormGroup>
                            <Label for="note">Опис</Label>
                            <Input type="text" name="note" id="note" value={note} onChange={this.handleChange} />
                        </FormGroup>
                        <Button color="primary" type="submit">Зберегти</Button>{' '}
                        <Button color="secondary" tag={Link} to={`/groupsOverview/${groupId}`}>Відміна</Button>
                    </Form>
                </Container>
            </div>
        );
    }
}

export default EditExpense;
