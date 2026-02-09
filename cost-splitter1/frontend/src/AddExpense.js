import React, { Component } from 'react';
import { Container, Form, FormGroup, Label, Input, Button } from 'reactstrap';
import { withRouter } from 'react-router-dom';
import AppNavbar from './AppNavbar';

class AddExpense extends Component {
    constructor(props) {
        super(props);
        this.state = {
            amount: '',
            note: '',
            payerId: '',
            users: []
        };
    }

    async componentDidMount() {
        const { id } = this.props.match.params;
        const groupResponse = await fetch(`/groups/${id}`);
        if (groupResponse.ok) {
            const group = await groupResponse.json();
            this.setState({ users: group.users });
        } else {
            console.error('Failed to fetch group details');
        }
    }

    handleChange = (event) => {
        const { name, value } = event.target;
        this.setState({ [name]: value });
    }

    handleSubmit = async (event) => {
        event.preventDefault();
        const { id } = this.props.match.params;
        const { amount, note, payerId } = this.state;

        const expense = {
            payer: { id: payerId },
            amount: parseFloat(amount),
            note: note,
            groupId: parseInt(id)
        };

        const response = await fetch('/expenses', {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json'
            },
            body: JSON.stringify(expense)
        });

        if (response.ok) {
            this.props.history.push(`/groupsOverview/${id}`);
        } else {
            console.error('Failed to add expense');
        }
    }

    handleCancel = () => {
        const { id } = this.props.match.params;
        this.props.history.push(`/groupsOverview/${id}`);
    }

    render() {
        const { amount, note, payerId, users } = this.state;

        const userOptions = users.map(user => (
            <option key={user.id} value={user.id}>
                {user.username}
            </option>
        ));

        return (
            <div>
                <AppNavbar />
                <Container>
                    <h2>Додати витрату</h2>
                    <Form onSubmit={this.handleSubmit}>
                        <FormGroup>
                            <Label for="amount">Сума</Label>
                            <Input type="number" name="amount" id="amount" value={amount} onChange={this.handleChange} required />
                        </FormGroup>
                        <FormGroup>
                            <Label for="note">Опис</Label>
                            <Input type="text" name="note" id="note" value={note} onChange={this.handleChange} required />
                        </FormGroup>
                        <FormGroup>
                            <Label for="payerId">Хто платив</Label>
                            <Input type="select" name="payerId" id="payerId" value={payerId} onChange={this.handleChange} required>
                                <option value="" disabled>Оберіть користувача</option>
                                {userOptions}
                            </Input>
                        </FormGroup>
                        <Button color="primary" type="submit" className="button-top-spacing">Зберегти</Button>{' '}
                        <Button color="secondary" onClick={this.handleCancel} className="button-top-spacing">Відміна</Button>
                    </Form>
                </Container>
            </div>
        );
    }
}

export default withRouter(AddExpense);
