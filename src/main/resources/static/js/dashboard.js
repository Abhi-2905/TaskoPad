let currentEmployeeId = null;
let employeeChatRefresh = null;
let socket = null;
let stompClient = null;
function loadEmployees() {

    fetch('/employees')

        .then(response => response.text())

        .then(data => {

            document.getElementById("content-area").innerHTML = data;

        });
}
function searchEmployee() {

    let keyword =
        document.getElementById("keyword").value;

    let department =
        document.getElementById("department").value;

    fetch('/searchEmployee?keyword='
        + encodeURIComponent(keyword)
        + '&department='
        + encodeURIComponent(department))

        .then(response => response.text())

        .then(data => {

            document.getElementById("content-area").innerHTML = data;

        });
}
function loadAddEmployee() {

    fetch('/addEmployee')

        .then(response => response.text())

        .then(data => {

            document.getElementById("content-area").innerHTML = data;

            bindEmployeeForm();

        });

}
function loadEditEmployee(id) {

    fetch('/editEmployee/' + id)

        .then(response => response.text())

        .then(data => {

            document.getElementById("content-area").innerHTML = data;

            bindEmployeeForm();

        });

}

function loadDashboard() {
    window.location.href = "/Admin_Index";
}

function loadEmpDashboard() {

    fetch('/Emp_Index')
        .then(res => res.text())
        .then(data => {
            document.getElementById('content-area').innerHTML = data;
        });

}
function deleteEmployee(id) {

    Swal.fire({
        title: 'Are you sure?',
        text: "You won't be able to recover this employee!",
        icon: 'warning',
        showCancelButton: true,
        confirmButtonColor: '#d33',
        cancelButtonColor: '#3085d6',
        confirmButtonText: 'Yes, Delete'
    }).then((result) => {

        if (result.isConfirmed) {

            fetch('/deleteEmployee/' + id, {
                method: 'POST'
            })
                .then(response => response.text())
                .then(data => {

                    Swal.fire({
                        icon: 'success',
                        title: 'Deleted!',
                        text: 'Employee deleted successfully.',
                        confirmButtonText: 'OK'
                    }).then(() => {

                        loadEmployees();

                    });

                });

        }

    });

}



function loadAddProject() {

    fetch('/addProject')
        .then(response => response.text())
        .then(data => {

            document.getElementById("content-area").innerHTML = data;

            bindProjectForm();

        });

}


function loadProjectsPage(page) {

    fetch('/projects?page=' + page)

        .then(response => response.text())

        .then(data => {

            document.getElementById("content-area")
                .innerHTML = data;

        });

}
function loadProjects() {

    fetch('/projects')

        .then(response => response.text())

        .then(data => {

            document.getElementById('content-area').innerHTML = data;

        });

}
function loadEditProject(id) {

    fetch('/editProject/' + id)

        .then(response => response.text())

        .then(data => {

            document.getElementById('content-area').innerHTML = data;

            bindProjectForm();

        });

}

function saveProject(event) {

    event.preventDefault();

    let form =
        document.getElementById("projectForm");

    let formData =
        new FormData(form);

    fetch('/saveProject', {

        method: 'POST',
        body: formData

    })

        .then(response => response.text())

        .then(data => {

            if (data === "success") {

                Swal.fire({
                    icon: 'success',
                    title: 'Project Saved Successfully',
                    confirmButtonText: 'OK'
                }).then(() => {

                    loadProjects();

                });
            }

        });

    return false;
}

function bindProjectForm() {

    const form =
        document.getElementById("projectForm");

    if (form) {

        form.onsubmit = saveProject;

    }

}
function bindEmployeeForm() {

    const form = document.getElementById("employeeForm");

    if (form) {

        form.addEventListener("submit", function (e) {

            e.preventDefault();

            let formData = new FormData(form);

            fetch('/saveEmployee', {
                method: 'POST',
                body: formData
            })
                .then(response => response.text())
                .then(data => {

                    if (data.startsWith("success|")) {

                        let parts = data.split("|");

                        let email = parts[1];

                        let password = parts[2];

                        Swal.fire({
                            icon: 'success',
                            title: 'Employee Added Successfully',
                            text: 'Credentials Generated',
                            confirmButtonText: 'View Credentials'
                        })
                            .then(() => {

                                Swal.fire({
                                    title: 'Login Credentials',
                                    html:
                                        '<b>Email:</b> ' + email +
                                        '<br><br>' +
                                        '<b>Password:</b> ' + password,
                                    icon: 'info',
                                    confirmButtonText: 'OK'
                                })
                                    .then(() => {

                                        loadEmployees();

                                    });

                            });

                    }
                    else if (data === "updated") {

                        Swal.fire({
                            icon: 'success',
                            title: 'Employee Updated Successfully',
                            confirmButtonText: 'OK'
                        }).then(() => {

                            loadEmployees();

                        });

                    }
                    else {

                        Swal.fire({
                            icon: 'error',
                            title: 'Employee Save Failed',
                            text: 'Email Already Exists',
                            confirmButtonText: 'OK'
                        });

                    }

                });

        });

    }

}

function loadTasks() {

    fetch('/task')
        .then(response => response.text())
        .then(data => {

            document.getElementById('content-area').innerHTML = data;

            bindTaskForm();

        });

}

function loadTasks() {

    fetch('/task')

        .then(response => response.text())

        .then(data => {

            document.getElementById('content-area').innerHTML = data;

        });

}

function loadEditTask(id) {

    fetch('/editTask/' + id)

        .then(response => response.text())

        .then(data => {

            document.getElementById("content-area").innerHTML = data;

        });
}
function saveTask() {

    let form = document.getElementById("taskForm");

    let formData = new FormData(form);

    fetch('/saveTask', {
        method: 'POST',
        body: formData
    })

        .then(response => response.text())

        .then(data => {

            // Close modal
            let modal = bootstrap.Modal.getInstance(
                document.getElementById('taskModal')
            );

            if (modal) {
                modal.hide();
            }

            // Remove backdrop manually
            document.querySelectorAll('.modal-backdrop')
                .forEach(el => el.remove());

            document.body.classList.remove('modal-open');
            document.body.style = '';

            // Success Message
            Swal.fire({
                icon: 'success',
                title: 'Task Saved Successfully',
                text: 'Your task has been saved.',
                confirmButtonText: 'OK'
            })

                .then(() => {

                    loadTasks();

                });

        })

        .catch(error => {

            Swal.fire({
                icon: 'error',
                title: 'Error',
                text: 'Failed to save task.'
            });

            console.error(error);

        });
}
function deleteTask(id) {

    Swal.fire({
        title: 'Delete Task?',
        text: "You won't be able to undo this action!",
        icon: 'warning',
        showCancelButton: true,
        confirmButtonText: 'Yes, Delete',
        cancelButtonText: 'Cancel'
    })

        .then((result) => {

            if (result.isConfirmed) {

                fetch('/deleteTask/' + id, {
                    method: 'POST'
                })

                    .then(response => response.text())

                    .then(data => {

                        if (data === "success") {

                            Swal.fire({
                                icon: 'success',
                                title: 'Task Deleted Successfully',
                                confirmButtonText: 'OK'
                            })

                                .then(() => {

                                    loadTasks();

                                });

                        }

                    });

            }

        });

}

function editTask(id) {

    fetch('/getTask/' + id)

        .then(response => response.json())

        .then(task => {

            document.getElementById("taskId").value =
                task.taskId;

            document.getElementById("taskTitle").value =
                task.taskTitle;

            document.getElementById("description").value =
                task.description || "";

            document.getElementById("priority").value =
                task.priority;

            document.getElementById("deadline").value =
                task.deadline;

            if (task.project) {
                document.getElementById("projectId").value =
                    task.project.id;
            }

            new bootstrap.Modal(
                document.getElementById('taskModal')
            ).show();

        });

}

function loadAssignTask(id) {

    fetch('/assignTask/' + id)

        .then(response => response.text())

        .then(data => {

            document.getElementById("content-area").innerHTML = data;

        });

}
function saveAssignment() {

    let form = document.getElementById("assignForm");

    let formData = new FormData(form);

    let employeeName =
        document.querySelector(
            'select[name="employeeId"] option:checked'
        ).text;

    fetch('/saveAssignment', {
        method: 'POST',
        body: formData
    })
        .then(response => response.text())
        .then(data => {

           Swal.fire({
               icon: "success",
               title: "Task Assigned!",
               text: `Task assigned successfully to ${employeeName}`,
               confirmButtonColor: "#3085d6",
               timer: 2000,
               showConfirmButton: false
           });
            setTimeout(() => {

                loadTasks();

            }, 2500);

        });

}
function loadTasksPage(page) {

    fetch('/task?page=' + page)

        .then(response => response.text())

        .then(data => {

            document.getElementById("content-area").innerHTML = data;

        });

}
function loadChecklist(taskId) {

    fetch('/tasks/' + taskId + '/checklist')

        .then(response => response.text())

        .then(data => {

            document.getElementById("content-area").innerHTML = data;

        })

        .catch(error => {

            console.error("Checklist Error:", error);

        });

}

function loadEmployeeTasks() {

    fetch('/employeeTasks')

        .then(response => response.text())

        .then(data => {

            document.getElementById("content-area").innerHTML = data;

        });

}
function loadEmployeeTasksPage(page) {

    fetch('/employeeTasks?page=' + page)

        .then(response => response.text())

        .then(data => {

            document.getElementById("content-area")
                .innerHTML = data;

        });

}
function loadEmployeeProjects() {

    console.log("Projects Clicked");

    fetch('/employeeProjects')
        .then(response => response.text())
        .then(data => {

            console.log(data);

            document.getElementById("content-area").innerHTML = data;

        })
        .catch(error => {

            console.error(error);

        });

}
function viewEmployeeProject(projectId) {

    fetch('/employeeProjectDetails/' + projectId)
        .then(response => response.text())
        .then(data => {

            document.getElementById("content-area").innerHTML = data;

        })
        .catch(error => {

            console.error(error);

        });

}
function loadEmployeesPage(page) {

    fetch('/employees?page=' + page)

        .then(response => response.text())

        .then(data => {

            document.getElementById("content-area")
                .innerHTML = data;

        });

}
function searchMyTasks() {

    let keyword =
        document.getElementById("taskKeyword").value;

    fetch('/searchMyTasks?keyword='
        + encodeURIComponent(keyword))

        .then(response => response.text())

        .then(data => {

            document.getElementById("content-area")
                .innerHTML = data;

        });

}
function filterMyTasks() {

    let status =
        document.getElementById("statusFilter").value;

    fetch('/filterMyTasks?status='
        + encodeURIComponent(status))

        .then(response => response.text())

        .then(data => {

            document.getElementById("content-area")
                .innerHTML = data;

        });

}
function showUpdateProgress(taskId) {

    Swal.fire({
        title: 'Update Progress',
        input: 'number',
        inputLabel: 'Enter progress (0 - 100)',
        inputAttributes: {
            min: 0,
            max: 100
        },
        showCancelButton: true,
        confirmButtonText: 'Update',
        cancelButtonText: 'Cancel'
    })

        .then((result) => {

            if (!result.isConfirmed) {
                return;
            }

            let progress = Number(result.value);

            if (!Number.isInteger(progress) ||
                progress < 0 ||
                progress > 100) {

                Swal.fire({
                    icon: 'error',
                    title: 'Invalid Progress',
                    text: 'Please enter a value between 0 and 100'
                });

                return;
            }

            fetch('/updateProgress', {

                method: 'POST',

                headers: {
                    'Content-Type': 'application/x-www-form-urlencoded'
                },

                body:
                    'taskId=' + taskId +
                    '&progress=' + progress
            })

                .then(response => response.text())

                .then(data => {

                    if (data === 'success') {

                        Swal.fire({
                            icon: 'success',
                            title: 'Progress Updated',
                            text: progress + '% completed',
                            confirmButtonText: 'OK'
                        })

                            .then(() => {

                                loadEmployeeTasks();

                            });

                    } else {

                        Swal.fire({
                            icon: 'error',
                            title: 'Update Failed'
                        });

                    }

                });

        });

}
function viewTaskFile(taskId, source) {

    let backFunction = "";

    if (source === "employee") {

        backFunction = "loadEmployeeTasks()";

    } else {

        backFunction = "loadTasks()";
    }

    document.getElementById("content-area").innerHTML =

        `<div class="mb-3">

        <button class="btn btn-secondary"
                onclick="${backFunction}">

            ← Back

        </button>

    </div>

    <iframe
        src="/viewTaskFile/${taskId}"
        width="100%"
        height="750px"
        style="border:none;">
    </iframe>`;
}
function deleteChecklist(event, url) {

    event.preventDefault();

    Swal.fire({
        title: 'Are you sure?',
        text: 'This checklist item will be deleted.',
        icon: 'warning',
        showCancelButton: true,
        confirmButtonColor: '#d33',
        cancelButtonColor: '#6c757d',
        confirmButtonText: 'Yes, delete it!'
    }).then((result) => {

        if (result.isConfirmed) {

            fetch(url, {
                method: 'GET'
            })
                .then(response => response.text())
                .then(data => {

                    document.getElementById("content-area").innerHTML = data;

                    Swal.fire({
                        icon: 'success',
                        title: 'Deleted!',
                        text: 'Checklist item deleted successfully.',
                        timer: 1500,
                        showConfirmButton: false
                    });

                })
                .catch(error => {

                    console.error(error);

                    Swal.fire({
                        icon: 'error',
                        title: 'Error!',
                        text: 'Unable to delete checklist item.'
                    });

                });

        }

    });

}

function saveChecklist(event, form) {

    event.preventDefault();

    fetch(form.action, {
        method: 'POST',
        body: new FormData(form)
    })
        .then(response => response.text())
        .then(data => {

            const modal = bootstrap.Modal.getInstance(
                document.getElementById('addChecklistModal')
            );

            if (modal) {
                modal.hide();
            }

            document.querySelectorAll('.modal-backdrop')
                .forEach(el => el.remove());

            document.body.classList.remove('modal-open');
            document.body.style = '';

            document.getElementById("content-area").innerHTML = data;

            Swal.fire({
                icon: 'success',
                title: 'Success!',
                text: 'Checklist item added successfully.',
                timer: 1500,
                showConfirmButton: false
            });

        })
        .catch(error => {

            console.error(error);

            Swal.fire({
                icon: 'error',
                title: 'Error!',
                text: 'Something went wrong.'
            });

        });

}

function completeChecklist(checklistId, taskId) {

    fetch('/completeChecklist', {
        method: 'POST',
        headers: {
            'Content-Type': 'application/x-www-form-urlencoded'
        },
        body: 'checklistId=' + checklistId
    })
        .then(response => response.text())
        .then(data => {

            if (data === "success") {

                Swal.fire({
                    icon: 'success',
                    title: 'Completed!',
                    text: 'Checklist updated successfully.',
                    timer: 1500,
                    showConfirmButton: false
                });

                // Reload employee checklist
                loadEmployeeChecklist(taskId);

            }

        });

}
function loadEmployeeChecklist(taskId) {

    fetch('/employeeChecklist/' + taskId)
        .then(response => response.text())
        .then(data => {

            document.getElementById("content-area").innerHTML = data;

        })
        .catch(error => {

            console.error("Checklist Error:", error);

        });

}

function loadNotifications() {

    console.log("Notifications Clicked");

    fetch('/employeeNotifications')
        .then(response => response.text())
        .then(data => {

            console.log("Response received");

            document.getElementById("content-area").innerHTML = data;

        })
        .catch(error => {

            console.error(error);

        });
}

function markAllNotificationsRead() {

    fetch('/markAllNotificationsRead', {
        method: 'POST'
    })
        .then(response => response.text())
        .then(data => {

            if (data === "success") {

                Swal.fire({
                    icon: 'success',
                    title: 'Success',
                    text: 'All notifications marked as read.',
                    timer: 1500,
                    showConfirmButton: false
                });

                // Reload the notification list
                loadNotifications();

            } else {

                Swal.fire({
                    icon: 'error',
                    title: 'Error',
                    text: 'Unable to mark notifications as read.'
                });

            }

        })
        .catch(error => {

            console.error(error);

            Swal.fire({
                icon: 'error',
                title: 'Error',
                text: 'Something went wrong.'
            });

        });

}
function loadAdminNotifications() {

    fetch('/adminNotifications')
        .then(response => response.text())
        .then(data => {

            document.getElementById("content-area").innerHTML = data;

        })
        .catch(error => {

            console.error("Error loading admin notifications:", error);

        });

}

function markAllAdminNotificationsRead() {

    fetch('/markAllAdminNotificationsRead', {
        method: 'POST'
    })
        .then(response => response.text())
        .then(data => {

            if (data === "success") {

                Swal.fire({
                    icon: 'success',
                    title: 'Success',
                    text: 'All admin notifications marked as read.',
                    timer: 1500,
                    showConfirmButton: false
                });

                // Reload notification page
                loadAdminNotifications();

            }

        })
        .catch(error => {

            console.error(error);

            Swal.fire({
                icon: 'error',
                title: 'Error',
                text: 'Unable to mark notifications as read.'
            });

        });

}
function sendMessageToAdmin() {

    let form = document.getElementById("contactAdminForm");

    let formData = new FormData(form);

    fetch('/sendMessageToAdmin', {
        method: 'POST',
        body: formData
    })
        .then(response => response.text())
        .then(data => {

            if (data === "success") {

                Swal.fire({
                    icon: 'success',
                    title: 'Success',
                    text: 'Message sent to Admin successfully.',
                    timer: 1500,
                    showConfirmButton: false
                });

                form.reset();

            }
            else {

                Swal.fire({
                    icon: 'error',
                    title: 'Error',
                    text: 'Unable to send message.'
                });

            }

        })
        .catch(error => {

            console.error(error);

            Swal.fire({
                icon: 'error',
                title: 'Error',
                text: 'Something went wrong.'
            });

        });

}

function loadContactAdmin() {

    fetch('/contactAdmin')
        .then(response => response.text())
        .then(data => {

            document.getElementById("content-area").innerHTML = data;

        });

}

function loadContactEmployees() {

    fetch('/contactEmployees')
        .then(response => response.text())
        .then(data => {

            document.getElementById("content-area").innerHTML = data;

        })
        .catch(error => {

            console.error("Error loading Contact Employees page:", error);

        });

}
function toggleSelectAll(selectAllCheckbox) {

    let employeeCheckboxes =
        document.querySelectorAll('.employee-checkbox');

    employeeCheckboxes.forEach(function (checkbox) {

        checkbox.checked = selectAllCheckbox.checked;

    });

}

function sendMessageToEmployees() {

    let form = document.getElementById("contactEmployeesForm");

    let formData = new FormData(form);

    fetch('/sendMessageToEmployees', {
        method: 'POST',
        body: formData
    })
        .then(response => response.text())
        .then(data => {

            if (data === "success") {

                Swal.fire({
                    icon: 'success',
                    title: 'Success',
                    text: 'Message sent successfully.',
                    timer: 1500,
                    showConfirmButton: false
                });

                form.reset();

                // Uncheck all employee checkboxes
                document.querySelectorAll('.employee-checkbox')
                    .forEach(cb => cb.checked = false);

                let selectAll =
                    document.getElementById('selectAll');

                if (selectAll) {
                    selectAll.checked = false;
                }
            }
            else if (data === "noEmployee") {

                Swal.fire({
                    icon: 'warning',
                    title: 'Warning',
                    text: 'Please select at least one employee.'
                });

            }
            else {

                Swal.fire({
                    icon: 'error',
                    title: 'Error',
                    text: 'Unable to send message.'
                });

            }

        })
        .catch(error => {

            console.error(error);

            Swal.fire({
                icon: 'error',
                title: 'Error',
                text: 'Something went wrong.'
            });

        });

}

function loadMyMessages() {

    fetch('/myMessages')
        .then(response => response.text())
        .then(data => {

            document.getElementById("sendSection").style.display = "none";
            document.getElementById("messagesSection").style.display = "block";

            document.getElementById("messagesContainer").innerHTML = data;

            // Change button text
            document.getElementById("messageToggleBtn").innerHTML =
                '<i class="lni lni-arrow-left"></i> Back to Send';

            document.getElementById("messageToggleBtn").onclick =
                showSendSection;
        })
        .catch(error => {

            console.error(error);

            Swal.fire(
                'Error',
                'Unable to load messages.',
                'error'
            );
        });
}


function showSendSection() {

    document.getElementById("messagesSection").style.display = "none";
    document.getElementById("sendSection").style.display = "block";

    document.getElementById("messageToggleBtn").innerHTML =
        '<i class="lni lni-list"></i> View Messages';

    document.getElementById("messageToggleBtn").onclick =
        loadMyMessages;
}

function loadEmployeeMessages() {

    fetch('/employeeMessages')
        .then(response => response.text())
        .then(data => {

            document.getElementById("sendSection").style.display = "none";
            document.getElementById("messagesSection").style.display = "block";

            document.getElementById("messagesContainer").innerHTML = data;

            document.getElementById("messageToggleBtn").innerHTML =
                '<i class="lni lni-arrow-left"></i> Back to Send';

            document.getElementById("messageToggleBtn").onclick =
                showEmployeeSendSection;
        })
        .catch(error => {

            console.error(error);

            Swal.fire(
                'Error',
                'Unable to load employee messages.',
                'error'
            );
        });
}
function viewEmployeeMessage(id) {

    fetch('/viewEmployeeMessage/' + id)
        .then(response => response.text())
        .then(data => {

            document.getElementById("messagesContainer").innerHTML = data;

        })
        .catch(error => {
            console.error(error);
        });
}
function loadSentMessagesStatus() {

    fetch('/sentMessagesStatus')
        .then(response => response.text())
        .then(data => {

            document.getElementById("messagesContainer").innerHTML = data;

        })
        .catch(error => {

            console.error(error);

            Swal.fire(
                'Error',
                'Unable to load sent messages.',
                'error'
            );
        });
}
function showEmployeeSendSection() {

    document.getElementById("messagesSection").style.display = "none";

    document.getElementById("sendSection").style.display = "block";

    document.getElementById("messageToggleBtn").innerHTML =
        '<i class="lni lni-list"></i> View Messages';

    document.getElementById("messageToggleBtn").onclick =
        loadEmployeeMessages;
}

function loadEmployeeFiles() {

    fetch('/employeeFiles')
        .then(response => response.text())
        .then(data => {

            document.getElementById("content-area").innerHTML = data;

        })
        .catch(error => {

            console.error(error);

            Swal.fire(
                'Error',
                'Unable to load files.',
                'error'
            );

        });

}
function uploadTaskReport(taskId) {

    const form = document.getElementById("uploadForm" + taskId);

    const formData = new FormData(form);

    fetch('/uploadTaskReport', {
        method: 'POST',
        body: formData
    })
        .then(response => {

            if (!response.ok) {
                throw new Error("Upload failed");
            }

            return response.text();
        })
        .then(data => {

            Swal.fire(
                'Success',
                'Report uploaded successfully!',
                'success'
            );

            // Reload Files page
            loadEmployeeFiles();

        })
        .catch(error => {

            console.error(error);

            Swal.fire(
                'Error',
                'Unable to upload report.',
                'error'
            );

        });
}

function viewEmployeeReport(reportId) {

    document.getElementById("content-area").innerHTML =

        `<div class="mb-3">

        <button class="btn btn-secondary"
                onclick="loadEmployeeFiles()">

            ← Back

        </button>

    </div>

    <iframe
        src="/viewTaskReport/${reportId}"
        width="100%"
        height="750px"
        style="border:none;">
    </iframe>`;
}
function loadAdminReports() {

    fetch('/adminReports')
        .then(response => response.text())
        .then(data => {

            document.getElementById("content-area").innerHTML = data;

        })
        .catch(error => {

            console.error(error);

            Swal.fire(
                'Error',
                'Unable to load reports.',
                'error'
            );

        });

}
function viewAdminReport(reportId) {

    document.getElementById("content-area").innerHTML =

        `<div class="mb-3">

         <button class="btn btn-secondary"
                 onclick="loadAdminReports()">

             ← Back

         </button>

     </div>

     <iframe
         src="/viewTaskReport/${reportId}"
         width="100%"
         height="750px"
         style="border:none;">
     </iframe>`;
}

function loadReport() {
    fetch('/reports')
        .then(response => response.text())
        .then(data => {
            document.getElementById('content-area').innerHTML = data;
        });
}

function filterMyFiles() {

    let status =
        document.getElementById("statusFilter").value;

    fetch('/filterMyFiles?status='
        + encodeURIComponent(status))

        .then(response => response.text())

        .then(data => {

            document.getElementById("content-area")
                .innerHTML = data;

        });

}

function searchMyTasks(pageType) {

    let keyword = document.getElementById("taskKeyword").value;

    fetch('/searchMyTasks?keyword='
        + encodeURIComponent(keyword)
        + '&pageType='
        + encodeURIComponent(pageType))

        .then(response => response.text())
        .then(data => {
            document.getElementById("content-area").innerHTML = data;
        });
}

function uploadTaskFile(taskId) {
    const form = document.getElementById('uploadForm-' + taskId);
    const fileInput = form.querySelector('input[name="uploadTaskFile"]');

    if (!fileInput || !fileInput.files || !fileInput.files[0]) {
        Swal.fire({
            icon: 'warning',
            title: 'No file selected',
            text: 'Please choose a file before uploading.'
        });
        return;
    }

    const formData = new FormData();
    formData.append('taskId', taskId);
    formData.append('uploadTaskFile', fileInput.files[0]);

    fetch('/uploadTaskFile', {
        method: 'POST',
        body: formData
    })
        .then(response => response.text())
        .then(data => {
            if (data === 'success') {
                Swal.fire({
                    icon: 'success',
                    title: 'File Uploaded',
                    text: 'The file was uploaded successfully.'
                }).then(() => {
                    loadEmployeeFiles();
                });
            } else {
                Swal.fire({
                    icon: 'error',
                    title: 'Upload Failed',
                    text: 'Something went wrong while uploading the file.'
                });
            }
        })
        .catch(() => {
            Swal.fire({
                icon: 'error',
                title: 'Upload Failed',
                text: 'Network error occurred.'
            });
        });
}
function goToEmpDashboard() {
    window.location.href = "/Emp_Index";
}
function initializeCalendar() {

    const calendarEl = document.getElementById('calendar');

    if (!calendarEl) {
        return;
    }

    const calendar = new FullCalendar.Calendar(calendarEl, {

        initialView: 'dayGridMonth',

        height: 'auto',

        events: '/calendar/events',

        eventClick: function(info) {

            Swal.fire({

                title: info.event.title,

                html:
                    '<b>Status:</b> ' +
                    info.event.extendedProps.status +

                    '<br><br>' +

                    '<b>Priority:</b> ' +
                    info.event.extendedProps.priority +

                    '<br><br>' +

                    '<b>Deadline:</b> ' +
                    info.event.extendedProps.deadline,

                icon: 'info',
                confirmButtonText: 'Close'

            });

        },
dateClick: function(info) {

    Swal.fire({

        title: 'Selected Date',

        text: info.dateStr,

        icon: 'info',

        confirmButtonText: 'OK'

    });

}
    });

    calendar.render();
}
function loadCalendar() {

    fetch('/calendar')
        .then(response => response.text())
        .then(data => {

            document.getElementById('content-area').innerHTML = data;

            initializeCalendar();

        });
}

function selectRole(role){

    document.getElementById("role").value = role;

    document.getElementById("adminBtn")
            .classList.remove("active-role");

    document.getElementById("employeeBtn")
            .classList.remove("active-role");

    if(role === "Admin"){
        document.getElementById("adminBtn")
                .classList.add("active-role");
    } else {
        document.getElementById("employeeBtn")
                .classList.add("active-role");
    }
}

function loadAdminChat() {

    fetch('/adminChat')
        .then(response => response.text())
        .then(html => {

            document.getElementById("content-area").innerHTML = html;

        });

}
function loadConversation(employeeId) {

    currentEmployeeId = employeeId;

    fetch('/conversation/' + employeeId)
        .then(response => response.text())
        .then(html => {

            document.getElementById("chatArea").innerHTML = html;



        });

}
function refreshMessages() {

    if (currentEmployeeId == null) {
        return;
    }

    const chatBox = document.getElementById("chatMessages");

    // Agar chat page open nahi hai to kuch mat karo
    if (!chatBox) {
        return;
    }

    fetch("/conversationMessages/" + currentEmployeeId)
        .then(response => response.text())
        .then(html => {

            chatBox.innerHTML = html;

            chatBox.scrollTop = chatBox.scrollHeight;

        })
        .catch(error => {

            console.log("Refresh Error :", error);

        });

}
function sendChatMessage(employeeId) {

    let message = document.getElementById("chatMessage").value;

    if (message.trim() === "") {
        return;
    }

    let formData = new FormData();

    // Get checked employees
    let selectedEmployees = getSelectedEmployees();

    // If nothing selected, use currently opened employee
    if (selectedEmployees.length === 0) {
        selectedEmployees.push(employeeId);
    }

    selectedEmployees.forEach(function(id){

        formData.append("employeeIds", id);

    });

    formData.append("message", message);

    fetch("/sendChatMessage", {

        method: "POST",
        body: formData

    })

    .then(response => response.text())

    .then(data => {

        if (data === "success") {

            document.getElementById("chatMessage").value = "";

            refreshMessages();

        }
        else {

            alert("Failed to send message.");

        }

    });

}

function sendEmployeeMessage() {

    let input = document.getElementById("employeeChatMessage");
    let message = input.value;

    if (message.trim() === "") {
        return;
    }

    let formData = new FormData();
    formData.append("message", message);

    fetch("/sendEmployeeMessage", {
        method: "POST",
        body: formData
    })
    .then(response => response.text())
    .then(data => {

       if (data === "success") {

           input.value = "";

       } else {

            alert("Message sending failed.");

        }

    });


}


function connectWebSocket() {

    // Already connected? Don't reconnect.
    if (stompClient != null && stompClient.connected) {
        return;
    }

    socket = new SockJS('/chat');

    stompClient = Stomp.over(socket);

    // Hide STOMP internal logs
    stompClient.debug = null;

    stompClient.connect({}, function (frame) {

        console.log("✅ WebSocket Connected");

        let employeeId = document.getElementById("employeeId")?.value;

        console.log("Employee ID : " + employeeId);

        if (!employeeId) {
            console.log("❌ Employee ID not found");
            return;
        }

     stompClient.subscribe("/topic/chat/" + employeeId, function (message) {

         console.log("Message Received");

         let data = JSON.parse(message.body);

         console.log(data);

        if (data.read === true) {

            updateSeenStatus(data);

        } else {

            appendMessage(data);

        }

     });
        console.log("✅ Subscribed : /topic/chat/" + employeeId);

    }, function (error) {

        console.log("❌ WebSocket Error");
        console.log(error);

    });

}

function updateSeenStatus(data) {

    console.log("Seen Event =", data);

    let tick = document.getElementById("status-" + data.messageId);

    console.log("Message Id =", data.messageId);
    console.log("Tick =", tick);

    if (tick) {
        tick.innerHTML = "✓✓";
    }

}
function loadEmployeeChat() {

    fetch('/employeeChat')
        .then(response => response.text())
        .then(html => {

            document.getElementById("content-area").innerHTML = html;

            connectWebSocket();

            startEmployeeChatRefresh();

        });

}
function startEmployeeChatRefresh() {

   if (employeeChatRefresh != null) {
      clearInterval(employeeChatRefresh);
    }

    employeeChatRefresh = setInterval(refreshEmployeeMessages, 2000);

}

function appendMessage(data) {

    const chatBox = document.querySelector("#content-area #chatMessages");

    if (!chatBox) {
        console.log("chatMessages div not found");
        return;
    }

    const wrapper = document.createElement("div");

    if (data.sender === "ADMIN") {

        wrapper.className = "d-flex justify-content-start mb-3";

        wrapper.innerHTML = `
            <div class="bg-light border rounded p-3" style="max-width:70%;">
                <div>${data.message}</div>
               <div class="d-flex justify-content-between align-items-center mt-1">

                   <small>${data.time}</small>

                   <small
                       class="message-status"
                       id="status-${data.messageId}">

                       ✓

                   </small>

               </div>
            </div>
        `;

    } else {

        wrapper.className = "d-flex justify-content-end mb-3";

        wrapper.innerHTML = `
            <div class="bg-primary text-white rounded p-3" style="max-width:70%;">
                <div>${data.message}</div>
                <small>${data.time}</small>
            </div>
        `;

    }

    chatBox.appendChild(wrapper);
    chatBox.scrollTop = chatBox.scrollHeight;
}
function refreshEmployeeMessages() {

    let input = document.getElementById("employeeChatMessage");

    // Don't refresh while the user is typing
    if (input && document.activeElement === input) {
        return;
    }

    fetch('/employeeChatMessages')
        .then(response => response.text())
        .then(html => {

            document.getElementById("chatMessages").innerHTML = html;

        });

}



function searchEmployees() {

    let input = document.getElementById("employeeSearch").value.toLowerCase();

    document.querySelectorAll(".employee-item").forEach(function(item){

        let name = item.getAttribute("data-name").toLowerCase();

        if(name.includes(input))
            item.style.display = "";
        else
            item.style.display = "none";

    });

}

function toggleAllEmployees(source){

    document.querySelectorAll(".employee-checkbox").forEach(function(box){

        if(box.closest(".employee-item").style.display !== "none")
            box.checked = source.checked;

    });

}

function getSelectedEmployees(){

    let ids = [];

    document.querySelectorAll(".employee-checkbox:checked").forEach(function(box){

        ids.push(box.value);

    });

    return ids;

}
setInterval(refreshMessages, 2000);